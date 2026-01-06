# High-Level Design: Instagram/Twitter Feed System

## 1. Requirements & Constraints

### Functional Requirements
1. **User Management**
   - User registration, authentication, profile management
   - Follow/unfollow users
   - Block/unblock users

2. **Post Management**
   - Create posts (text, images, videos)
   - Edit/delete posts
   - Like/unlike posts
   - Comment on posts
   - Share/repost posts

3. **Feed Generation**
   - Home feed: Timeline of posts from followed users
   - User feed: All posts by a specific user
   - Trending feed: Popular posts based on engagement
   - Personalized feed: ML-based ranking

4. **Real-time Features**
   - Real-time notifications (likes, comments, follows)
   - Live feed updates
   - Real-time engagement metrics

### Non-Functional Requirements
- **Scalability**: Support 500M users, 1B posts/day, 10K reads/sec per user
- **Availability**: 99.9% uptime
- **Latency**: Feed generation < 200ms (p95)
- **Consistency**: Eventual consistency acceptable for feed
- **Durability**: No data loss

### Constraints
- Read-heavy system (100:1 read/write ratio)
- Feed freshness: Posts appear within 5 seconds
- Support media files up to 100MB per post

---

## 2. Capacity Estimation

### Traffic Estimates
- **Total Users**: 500M
- **Daily Active Users (DAU)**: 200M (40%)
- **Posts per day**: 1B (5 posts/user/day average)
- **Reads per day**: 100B (500 reads/user/day average)
- **Peak QPS**: 
  - Write: 1B posts / 86400 sec ≈ 12K writes/sec
  - Read: 100B reads / 86400 sec ≈ 1.2M reads/sec
  - Peak factor (3x): 36K writes/sec, 3.6M reads/sec

### Storage Estimates
- **Text posts**: 1B posts × 280 chars × 1 byte = 280 GB/day
- **Images**: 1B posts × 50% × 200 KB = 100 TB/day
- **Videos**: 1B posts × 20% × 5 MB = 1 PB/day
- **Metadata**: 1B posts × 1 KB = 1 TB/day
- **5-year storage**: ~2 EB total

### Bandwidth Estimates
- **Upload**: 36K writes/sec × 5 MB (avg) = 180 GB/sec
- **Download**: 3.6M reads/sec × 500 KB (avg) = 1.8 TB/sec

---

## 3. System APIs

### Core APIs

```
POST /api/v1/users/register
POST /api/v1/users/login
GET  /api/v1/users/{userId}/profile
PUT  /api/v1/users/{userId}/profile

POST /api/v1/posts
GET  /api/v1/posts/{postId}
PUT  /api/v1/posts/{postId}
DELETE /api/v1/posts/{postId}

POST /api/v1/users/{userId}/follow
DELETE /api/v1/users/{userId}/follow

GET  /api/v1/feed/home?userId={userId}&page={page}&limit={limit}
GET  /api/v1/feed/user/{userId}?page={page}&limit={limit}
GET  /api/v1/feed/trending?page={page}&limit={limit}

POST /api/v1/posts/{postId}/like
DELETE /api/v1/posts/{postId}/like
POST /api/v1/posts/{postId}/comments
GET  /api/v1/posts/{postId}/comments?page={page}&limit={limit}

GET  /api/v1/notifications?userId={userId}&page={page}&limit={limit}
```

---

## 4. Database Design

### Data Models

#### Users Table
```sql
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    bio TEXT,
    profile_image_url VARCHAR(500),
    follower_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    post_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) PARTITION BY HASH(user_id);
```

#### Posts Table
```sql
CREATE TABLE posts (
    post_id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    content TEXT,
    media_urls JSON,  -- Array of media URLs
    media_type ENUM('text', 'image', 'video', 'mixed'),
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    share_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id_created_at (user_id, created_at DESC),
    INDEX idx_created_at (created_at DESC),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) PARTITION BY HASH(post_id);
```

#### Follows Table
```sql
CREATE TABLE follows (
    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (follower_id, followee_id),
    INDEX idx_followee_id (followee_id),
    INDEX idx_follower_id (follower_id),
    FOREIGN KEY (follower_id) REFERENCES users(user_id),
    FOREIGN KEY (followee_id) REFERENCES users(user_id)
) PARTITION BY HASH(follower_id);
```

#### Likes Table
```sql
CREATE TABLE likes (
    like_id BIGINT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_like (post_id, user_id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (post_id) REFERENCES posts(post_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) PARTITION BY HASH(post_id);
```

#### Comments Table
```sql
CREATE TABLE comments (
    comment_id BIGINT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    parent_comment_id BIGINT,  -- For nested comments
    like_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_post_id_created_at (post_id, created_at DESC),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (post_id) REFERENCES posts(post_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) PARTITION BY HASH(post_id);
```

#### Feed Cache Table (Pre-computed)
```sql
CREATE TABLE user_feeds (
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    score DECIMAL(10,6),  -- Ranking score
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, post_id),
    INDEX idx_user_id_score (user_id, score DESC),
    INDEX idx_user_id_created_at (user_id, created_at DESC)
) PARTITION BY HASH(user_id);
```

### Database Sharding Strategy

**Sharding Key**: `user_id` (for user-related data), `post_id` (for post-related data)

**Sharding Approach**: 
- **Range-based sharding** for initial setup
- **Consistent hashing** for dynamic scaling
- **Shard count**: Start with 1000 shards, scale to 10K as needed

**Shard Distribution**:
- Users: Shard by `user_id % num_shards`
- Posts: Shard by `post_id % num_shards`
- Follows: Shard by `follower_id % num_shards`
- Feed cache: Shard by `user_id % num_shards`

---

## 5. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                             │
│              (Web, Mobile iOS, Mobile Android)                   │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ HTTPS
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                      CDN (CloudFront)                            │
│              Static assets, cached responses                     │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                    Load Balancer (ALB/NLB)                       │
│              Round-robin, health checks, SSL termination         │
└────────────────────────────┬────────────────────────────────────┘
                             │
                ┌────────────┴────────────┐
                │                         │
┌───────────────▼────────────┐  ┌─────────▼──────────────┐
│      API Gateway           │  │   Media Service        │
│  (Kong/AWS API Gateway)    │  │  (Upload/Download)     │
│  - Rate limiting           │  │  - S3/Cloud Storage    │
│  - Authentication          │  │  - CDN integration     │
│  - Request routing         │  │  - Transcoding         │
└───────────────┬────────────┘  └────────────────────────┘
                │
    ┌───────────┼───────────┬───────────┬──────────────┐
    │           │           │           │              │
┌───▼───┐  ┌───▼───┐  ┌───▼───┐  ┌───▼───┐  ┌────────▼────┐
│ User  │  │ Post  │  │ Feed  │  │Social │  │Notification│
│Service│  │Service│  │Service│  │Service│  │  Service   │
└───┬───┘  └───┬───┘  └───┬───┘  └───┬───┘  └─────┬──────┘
    │          │          │          │            │
    │          │          │          │            │
┌───▼──────────▼──────────▼──────────▼────────────▼──────┐
│              Message Queue (Kafka/SQS)                  │
│         - Post creation events                          │
│         - Like/comment events                           │
│         - Follow events                                 │
│         - Feed update events                            │
└────────────────────┬───────────────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
┌───────▼───┐  ┌─────▼─────┐  ┌──▼──────────┐
│   Redis   │  │  Database │  │  Search     │
│  Cluster  │  │  (MySQL/  │  │  (Elastic   │
│           │  │PostgreSQL)│  │  Search)    │
│ - Cache   │  │           │  │             │
│ - Feed    │  │ - Sharded │  │ - Full-text │
│ - Counters│  │ - Master- │  │   search    │
│           │  │   Slave   │  │ - Analytics │
└───────────┘  └───────────┘  └─────────────┘
```

---

## 6. Component Design

### 6.1 User Service
- **Responsibilities**: Authentication, user profile management, user search
- **Database**: Users table (sharded by user_id)
- **Cache**: Redis for active user sessions, profile data
- **APIs**: Register, login, get/update profile, search users

### 6.2 Post Service
- **Responsibilities**: Create, read, update, delete posts
- **Database**: Posts table (sharded by post_id)
- **Cache**: 
  - Redis: Hot posts (last 24 hours)
  - CDN: Media files
- **Storage**: S3/Cloud Storage for media files
- **APIs**: CRUD operations for posts

### 6.3 Feed Service
- **Responsibilities**: Generate home feed, user feed, trending feed
- **Strategies**:
  1. **Pull Model (Fan-out on Read)**: Fetch posts from followed users on-demand
  2. **Push Model (Fan-out on Write)**: Pre-compute feeds when posts are created
  3. **Hybrid Model**: Push for active users, pull for inactive users

**Recommended: Hybrid Model**

#### Feed Generation Algorithm
```
For each user:
  If user is active (logged in last 7 days):
    Use pre-computed feed (Push model)
  Else:
    Generate feed on-demand (Pull model)

Pre-computation (Push):
  When user posts:
    For each follower:
      Add post to follower's feed cache
      Maintain feed size (e.g., top 1000 posts)
```

- **Database**: 
  - Feed cache table (pre-computed feeds)
  - Posts table (for on-demand generation)
- **Cache**: Redis for hot feeds (last 100 posts per user)
- **APIs**: Get home feed, user feed, trending feed

### 6.4 Social Graph Service
- **Responsibilities**: Follow/unfollow, get followers/following
- **Database**: Follows table (sharded by follower_id)
- **Cache**: Redis for follower/following lists (active users)
- **APIs**: Follow, unfollow, get followers, get following

### 6.5 Engagement Service
- **Responsibilities**: Likes, comments, shares
- **Database**: Likes, Comments tables
- **Cache**: Redis for like counts, recent comments
- **Message Queue**: Publish events for feed updates
- **APIs**: Like, comment, share operations

### 6.6 Notification Service
- **Responsibilities**: Real-time notifications
- **Database**: Notifications table
- **Real-time**: WebSocket/Server-Sent Events (SSE)
- **Message Queue**: Consume engagement events
- **APIs**: Get notifications, mark as read

---

## 7. Scalability Strategies

### 7.1 Caching Strategy

#### Multi-Level Caching

**Level 1: CDN (CloudFront)**
- Static assets (images, videos)
- Cache TTL: 1 year
- Geographic distribution

**Level 2: Application Cache (Redis)**
- **Feed Cache**: 
  - Key: `feed:{userId}`
  - Value: List of post IDs (sorted by score)
  - TTL: 1 hour
  - Size: Top 1000 posts per user
  
- **Post Cache**:
  - Key: `post:{postId}`
  - Value: Post object (JSON)
  - TTL: 24 hours
  
- **User Cache**:
  - Key: `user:{userId}`
  - Value: User profile (JSON)
  - TTL: 1 hour
  
- **Social Graph Cache**:
  - Key: `followers:{userId}`, `following:{userId}`
  - Value: Set of user IDs
  - TTL: 6 hours

- **Counters Cache**:
  - Key: `likes:{postId}`, `comments:{postId}`
  - Value: Count (integer)
  - TTL: 5 minutes
  - Write-through to database

**Level 3: Local Cache (In-Memory)**
- Frequently accessed data (e.g., current user session)
- TTL: 5 minutes
- Size limit: 100MB per instance

#### Cache Invalidation Strategy
- **Write-through**: Update cache and DB simultaneously
- **Write-behind**: Update cache first, async DB update
- **TTL-based**: Automatic expiration
- **Event-driven**: Invalidate on updates via message queue

### 7.2 Database Sharding

#### Sharding Strategy
- **Horizontal Sharding**: Partition tables across multiple databases
- **Shard Key**: 
  - User-related: `user_id`
  - Post-related: `post_id`
- **Consistent Hashing**: For dynamic shard addition/removal

#### Shard Management
- **Shard Locator Service**: Maps user_id/post_id to shard
- **Cross-shard Queries**: Minimize with denormalization
- **Shard Rebalancing**: Automated based on load metrics

#### Replication Strategy
- **Master-Slave Replication**: 
  - 1 Master (writes) + 2 Replicas (reads) per shard
  - Read replicas for scaling reads
  - Automatic failover
- **Consistency**: 
  - Strong consistency for writes (master)
  - Eventual consistency for reads (replicas)

### 7.3 Async Processing

#### Message Queue Architecture (Kafka)

**Topics**:
1. **post-created**: New post events
2. **post-updated**: Post edit/delete events
3. **like-events**: Like/unlike events
4. **comment-events**: Comment creation events
5. **follow-events**: Follow/unfollow events
6. **feed-updates**: Feed regeneration events

**Consumers**:
- **Feed Generator Service**: Consumes post-created, generates feeds
- **Notification Service**: Consumes engagement events
- **Analytics Service**: Consumes all events for metrics
- **Search Indexer**: Consumes post-created for search indexing

**Benefits**:
- Decoupling services
- Async processing (non-blocking)
- Retry mechanism for failures
- Scalable consumer groups

### 7.4 Microservices Architecture

**Service Boundaries**:
- User Service
- Post Service
- Feed Service
- Social Graph Service
- Engagement Service
- Notification Service
- Media Service
- Search Service
- Analytics Service

**Communication**:
- **Synchronous**: REST APIs for request-response
- **Asynchronous**: Message queues for events
- **Service Discovery**: Consul/Eureka
- **API Gateway**: Single entry point, routing, rate limiting

### 7.5 Load Balancing

**Strategies**:
- **Application Load Balancer (ALB)**: 
  - Layer 7 (HTTP/HTTPS)
  - Health checks
  - SSL termination
  - Path-based routing
  
- **Network Load Balancer (NLB)**:
  - Layer 4 (TCP)
  - Ultra-low latency
  - Static IP addresses

**Load Balancing Algorithms**:
- **Round-robin**: Equal distribution
- **Least connections**: Route to server with fewest connections
- **Weighted round-robin**: Based on server capacity
- **Geographic**: Route to nearest data center

### 7.6 Rate Limiting

**Strategies**:
- **Token Bucket**: Allow bursts, smooth rate
- **Sliding Window**: Fixed window with smooth transitions
- **Leaky Bucket**: Constant output rate

**Implementation**:
- **API Gateway Level**: Global rate limits
- **Service Level**: Per-user rate limits
- **Redis-based**: Distributed rate limiting

**Limits**:
- **Anonymous**: 100 requests/minute
- **Authenticated**: 1000 requests/minute
- **Feed API**: 60 requests/minute per user
- **Post creation**: 10 posts/minute per user

---

## 8. Consistency Models

### 8.1 CAP Theorem Trade-offs

**Consistency Requirements by Feature**:

1. **Strong Consistency**:
   - User authentication
   - Post creation (write)
   - Payment transactions
   - Account settings

2. **Eventual Consistency** (Acceptable):
   - Feed generation (5-second delay OK)
   - Like/comment counts
   - Follower counts
   - Trending feeds

### 8.2 Consistency Strategies

**Read-After-Write Consistency**:
- Problem: User posts, but doesn't see it in feed immediately
- Solution: 
  - Write to feed cache immediately after post creation
  - Or: Include user's own posts in feed query

**Causal Consistency**:
- Comments appear after post is visible
- Notifications appear after events occur

**Eventual Consistency**:
- Like counts updated asynchronously
- Feed updates via message queue (5-second delay acceptable)

---

## 9. Feed Generation Deep Dive

### 9.1 Feed Generation Strategies

#### Strategy 1: Pull Model (Fan-out on Read)
**How it works**:
- User requests feed
- System fetches list of followed users
- Queries posts from followed users
- Ranks and returns top N posts

**Pros**:
- Simple implementation
- Always fresh data
- Low write overhead

**Cons**:
- High read latency (multiple DB queries)
- Doesn't scale for users with many followers
- Database load spikes during peak hours

**Use case**: Small-scale system, inactive users

#### Strategy 2: Push Model (Fan-out on Write)
**How it works**:
- User creates post
- System finds all followers
- Writes post to each follower's feed cache
- Feed read is just cache lookup

**Pros**:
- Fast reads (single cache lookup)
- Predictable load
- Low latency

**Cons**:
- High write overhead (celebrity problem)
- Storage overhead (duplicate posts)
- Stale feeds if user unfollows

**Use case**: Active users, small follower counts

#### Strategy 3: Hybrid Model (Recommended)
**How it works**:
- **Active users** (logged in last 7 days): Push model
- **Inactive users**: Pull model
- **Celebrities** (>1M followers): Pull model for their posts

**Implementation**:
```
When user posts:
  If user.follower_count < 1M:
    For each active follower:
      Add to feed cache
  Else:
    Skip push (will be pulled on read)

When user requests feed:
  If user is active:
    Return from feed cache
  Else:
    Generate on-demand (pull)
```

**Pros**:
- Best of both worlds
- Handles celebrity problem
- Optimized for common case

**Cons**:
- More complex implementation
- Requires user activity tracking

### 9.2 Feed Ranking Algorithm

**Factors**:
1. **Recency**: Newer posts ranked higher
2. **Engagement**: Likes, comments, shares
3. **User affinity**: Closer connections ranked higher
4. **Content type**: Videos > Images > Text
5. **User preferences**: ML-based personalization

**Score Calculation**:
```
score = (recency_score × 0.3) + 
        (engagement_score × 0.4) + 
        (affinity_score × 0.2) + 
        (content_score × 0.1)
```

**ML Model**:
- Features: User history, engagement patterns, content preferences
- Training: Historical click-through rates
- Updates: Daily retraining

---

## 10. Handling Scale Challenges

### 10.1 Celebrity Problem

**Problem**: User with 10M followers creates post → 10M feed cache writes

**Solutions**:
1. **Separate handling**: Celebrities use pull model
2. **Lazy fan-out**: Write to cache on first read
3. **Tiered approach**: 
   - < 1K followers: Full push
   - 1K-100K: Partial push (active followers only)
   - > 100K: Pull model

### 10.2 Hot Partition Problem

**Problem**: Popular posts cause shard overload

**Solutions**:
1. **Cache aggressively**: Hot posts in Redis
2. **Read replicas**: Distribute read load
3. **Denormalization**: Store post data in feed cache

### 10.3 Feed Freshness

**Problem**: Stale feeds after unfollow/block

**Solutions**:
1. **Event-driven invalidation**: Remove posts on unfollow
2. **TTL-based refresh**: Regenerate feed every hour
3. **Lazy cleanup**: Remove on read if user unfollowed

---

## 11. Monitoring & Observability

### Key Metrics
- **Latency**: P50, P95, P99 for feed generation
- **Throughput**: Requests per second
- **Error Rate**: 4xx, 5xx errors
- **Cache Hit Rate**: Redis cache effectiveness
- **Database Load**: Query latency, connection pool usage
- **Queue Depth**: Message queue backlog

### Tools
- **APM**: New Relic, Datadog
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Metrics**: Prometheus + Grafana
- **Tracing**: Jaeger, Zipkin

---

## 12. Security Considerations

1. **Authentication**: JWT tokens, OAuth 2.0
2. **Authorization**: Role-based access control (RBAC)
3. **Rate Limiting**: Prevent abuse
4. **Input Validation**: Sanitize user inputs
5. **SQL Injection**: Parameterized queries
6. **XSS Prevention**: Content Security Policy (CSP)
7. **Media Security**: Signed URLs, access control
8. **DDoS Protection**: CloudFlare, AWS Shield

---

## 13. Disaster Recovery

1. **Backup Strategy**:
   - Database: Daily full backups, hourly incremental
   - Media: S3 versioning, cross-region replication
   
2. **Failover**:
   - Multi-region deployment
   - Automatic failover for databases
   - DNS failover for services

3. **Data Replication**:
   - Cross-region replication for critical data
   - RTO: 1 hour, RPO: 15 minutes

---

## 14. Future Enhancements

1. **Real-time Feed Updates**: WebSocket/SSE for live feed
2. **Advanced ML Ranking**: Deep learning models
3. **Stories/Ephemeral Content**: 24-hour expiring posts
4. **Live Streaming**: Real-time video streaming
5. **Advanced Search**: Full-text search with filters
6. **Recommendation Engine**: Discover new content/users

---

## Summary

This design addresses:
✅ **Scalability**: Sharding, caching, async processing
✅ **Availability**: Replication, failover, multi-region
✅ **Performance**: Multi-level caching, CDN, optimized queries
✅ **Consistency**: Eventual consistency where acceptable
✅ **Reliability**: Message queues, retries, monitoring

**Key Trade-offs**:
- **Consistency vs Availability**: Eventual consistency for feeds (CAP: AP)
- **Latency vs Freshness**: 5-second delay acceptable for feed updates
- **Storage vs Compute**: Pre-computed feeds (storage) vs on-demand (compute)
- **Complexity vs Performance**: Hybrid model more complex but better performance

