# Amazon Locker - High-Level Design (HLD)

## Table of Contents
1. [System Overview](#system-overview)
2. [Requirements](#requirements)
3. [High-Level Architecture](#high-level-architecture)
4. [Core Components](#core-components)
5. [Data Models](#data-models)
6. [API Design](#api-design)
7. [Integration Points](#integration-points)
8. [Security Design](#security-design)
9. [Scalability & Performance](#scalability--performance)
10. [Reliability & Availability](#reliability--availability)
11. [Technology Stack](#technology-stack)

---

## System Overview

Amazon Locker is a self-service delivery system that allows customers to pick up packages from secure lockers located at convenient locations (stores, malls, transit stations, etc.). The system handles package delivery, locker assignment, access control, and customer notifications.

### Key Use Cases
1. **Package Delivery**: Delivery personnel deposit packages into available lockers
2. **Customer Pickup**: Customers retrieve packages using passcode/QR code
3. **Locker Management**: Monitor locker availability, status, and maintenance
4. **Returns**: Customers can return items using lockers
5. **Multi-carrier Support**: Support for Amazon and third-party carriers

---

## Requirements

### Functional Requirements
1. **Locker Assignment**
   - Automatically assign appropriate locker size (small, medium, large) based on package dimensions
   - Handle real-time availability updates
   - Support multiple packages per order

2. **Access Control**
   - Generate secure, time-limited passcodes
   - Support QR code-based access
   - Validate access attempts with rate limiting

3. **Notifications**
   - Notify customers when package is delivered
   - Send pickup reminders
   - Alert on failed access attempts

4. **Locker Operations**
   - Real-time locker status monitoring
   - Remote locker door control
   - Handle locker malfunctions

5. **Returns**
   - Support package returns via lockers
   - Generate return labels
   - Track return status

### Non-Functional Requirements
- **Scalability**: Support millions of lockers and packages
- **Availability**: 99.9% uptime
- **Latency**: < 200ms for API responses
- **Security**: Secure passcode generation, encryption, fraud prevention
- **Reliability**: Handle network failures, locker malfunctions gracefully

---

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                            │
├─────────────────────────────────────────────────────────────────┤
│  Mobile App  │  Web App  │  Delivery App  │  Admin Dashboard   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      API Gateway / Load Balancer                │
│              (Rate Limiting, Authentication, Routing)            │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Locker     │    │   Package    │    │ Notification │
│   Service    │    │   Service    │    │   Service    │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Message Queue (Kafka/RabbitMQ)                │
│         (Event-driven communication, async processing)           │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Locker      │    │  Package     │    │  Passcode    │
│  Manager     │    │  Manager     │    │  Generator   │
│  Service     │    │  Service     │    │  Service     │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Database Layer (Sharded)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │
│  │   Primary    │  │   Replica    │  │   Cache      │         │
│  │   (Write)    │  │   (Read)     │  │  (Redis)     │         │
│  └──────────────┘  └──────────────┘  └──────────────┘         │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    External Integrations                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │
│  │   Amazon     │  │   Shipping   │  │   Payment    │         │
│  │   Order      │  │   Carriers   │  │   Service    │         │
│  │   Service    │  │              │  │              │         │
│  └──────────────┘  └──────────────┘  └──────────────┘         │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Locker Hardware Layer                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │
│  │   Locker     │  │   IoT        │  │   Edge       │         │
│  │   Controllers│  │   Gateway   │  │   Devices    │         │
│  └──────────────┘  └──────────────┘  └──────────────┘         │
└─────────────────────────────────────────────────────────────────┘
```

---

## Core Components

### 1. **API Gateway**
- **Responsibilities**:
  - Request routing and load balancing
  - Authentication and authorization
  - Rate limiting
  - Request/response transformation
  - API versioning

### 2. **Locker Service**
- **Responsibilities**:
  - Locker discovery and availability management
  - Real-time locker status updates
  - Locker assignment logic
  - Handle locker operations (open/close doors)
  - Locker health monitoring

### 3. **Package Service**
- **Responsibilities**:
  - Package lifecycle management
  - Package-to-locker assignment
  - Package tracking
  - Return processing
  - Package size validation

### 4. **Passcode Generator Service**
- **Responsibilities**:
  - Secure passcode generation
  - QR code generation
  - Passcode validation
  - Time-based expiration management
  - Access attempt tracking

### 5. **Notification Service**
- **Responsibilities**:
  - Email notifications
  - SMS notifications
  - Push notifications
  - Notification templates
  - Delivery status updates

### 6. **Locker Manager Service**
- **Responsibilities**:
  - Direct communication with locker hardware
  - Door control commands
  - Sensor data processing
  - Locker maintenance scheduling
  - Fault detection and reporting

### 7. **Event Processing Service**
- **Responsibilities**:
  - Event ingestion from message queue
  - Event routing and processing
  - Event replay for failure recovery
  - Event logging and auditing

---

## Data Models

### Locker Entity
```json
{
  "lockerId": "string (UUID)",
  "locationId": "string",
  "address": {
    "street": "string",
    "city": "string",
    "state": "string",
    "zipCode": "string",
    "coordinates": {
      "latitude": "float",
      "longitude": "float"
    }
  },
  "lockerUnits": [
    {
      "unitId": "string",
      "size": "SMALL | MEDIUM | LARGE",
      "status": "AVAILABLE | OCCUPIED | MAINTENANCE | OUT_OF_ORDER",
      "doorStatus": "OPEN | CLOSED | LOCKED",
      "lastMaintenanceDate": "datetime"
    }
  ],
  "operationalHours": {
    "openTime": "HH:MM",
    "closeTime": "HH:MM",
    "timezone": "string"
  },
  "status": "ACTIVE | INACTIVE | MAINTENANCE",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Package Entity
```json
{
  "packageId": "string (UUID)",
  "orderId": "string",
  "customerId": "string",
  "lockerId": "string",
  "lockerUnitId": "string",
  "dimensions": {
    "length": "float (cm)",
    "width": "float (cm)",
    "height": "float (cm)"
  },
  "weight": "float (kg)",
  "size": "SMALL | MEDIUM | LARGE",
  "status": "ASSIGNED | DELIVERED | PICKED_UP | RETURNED | EXPIRED",
  "passcode": "string (encrypted)",
  "qrCode": "string (URL)",
  "deliveredAt": "datetime",
  "pickupDeadline": "datetime",
  "pickedUpAt": "datetime",
  "carrierId": "string",
  "trackingNumber": "string",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Passcode Entity
```json
{
  "passcodeId": "string (UUID)",
  "packageId": "string",
  "lockerId": "string",
  "lockerUnitId": "string",
  "passcodeHash": "string (bcrypt)",
  "qrCodeToken": "string (JWT)",
  "accessAttempts": "integer",
  "maxAttempts": "integer (default: 3)",
  "expiresAt": "datetime",
  "usedAt": "datetime",
  "isActive": "boolean",
  "createdAt": "datetime"
}
```

### Locker Availability Cache
```json
{
  "lockerId": "string",
  "availableUnits": {
    "SMALL": "integer",
    "MEDIUM": "integer",
    "LARGE": "integer"
  },
  "lastUpdated": "datetime",
  "ttl": "integer (seconds)"
}
```

---

## API Design

### 1. **Locker Discovery API**
```
GET /api/v1/lockers/search
Query Parameters:
  - latitude: float (required)
  - longitude: float (required)
  - radius: integer (km, default: 5)
  - packageSize: SMALL | MEDIUM | LARGE (optional)
  - availableOnly: boolean (default: true)

Response:
{
  "lockers": [
    {
      "lockerId": "string",
      "locationName": "string",
      "address": {...},
      "distance": "float (km)",
      "availableUnits": {
        "SMALL": 5,
        "MEDIUM": 3,
        "LARGE": 2
      },
      "operationalHours": {...}
    }
  ],
  "totalCount": "integer"
}
```

### 2. **Assign Package to Locker API**
```
POST /api/v1/packages/{packageId}/assign
Request Body:
{
  "lockerId": "string",
  "preferredSize": "SMALL | MEDIUM | LARGE (optional)",
  "deliveryDate": "datetime"
}

Response:
{
  "packageId": "string",
  "lockerId": "string",
  "lockerUnitId": "string",
  "assignedSize": "SMALL | MEDIUM | LARGE",
  "passcode": "string (only for delivery personnel)",
  "qrCodeUrl": "string",
  "pickupDeadline": "datetime"
}
```

### 3. **Generate Passcode API**
```
POST /api/v1/packages/{packageId}/passcode
Headers:
  - Authorization: Bearer <token>

Response:
{
  "passcodeId": "string",
  "passcode": "string (6-8 digits)",
  "qrCodeUrl": "string",
  "expiresAt": "datetime",
  "maxAttempts": "integer"
}
```

### 4. **Validate Passcode API**
```
POST /api/v1/lockers/{lockerId}/validate
Request Body:
{
  "passcode": "string",
  "lockerUnitId": "string (optional)"
}

Response:
{
  "isValid": "boolean",
  "packageId": "string",
  "lockerUnitId": "string",
  "doorOpenCommand": "string (encrypted token)",
  "expiresIn": "integer (seconds)"
}
```

### 5. **Open Locker Door API**
```
POST /api/v1/lockers/{lockerId}/units/{unitId}/open
Request Body:
{
  "doorOpenToken": "string (from validate passcode)"
}

Response:
{
  "success": "boolean",
  "doorStatus": "OPEN",
  "packageId": "string"
}
```

### 6. **Package Pickup Confirmation API**
```
POST /api/v1/packages/{packageId}/pickup
Request Body:
{
  "lockerId": "string",
  "lockerUnitId": "string",
  "doorStatus": "CLOSED"
}

Response:
{
  "success": "boolean",
  "packageId": "string",
  "pickedUpAt": "datetime"
}
```

### 7. **Locker Status API**
```
GET /api/v1/lockers/{lockerId}/status

Response:
{
  "lockerId": "string",
  "status": "ACTIVE | INACTIVE | MAINTENANCE",
  "units": [
    {
      "unitId": "string",
      "size": "SMALL | MEDIUM | LARGE",
      "status": "AVAILABLE | OCCUPIED | MAINTENANCE",
      "doorStatus": "OPEN | CLOSED | LOCKED"
    }
  ],
  "lastUpdated": "datetime"
}
```

---

## Integration Points

### 1. **Amazon Order Management System**
- **Purpose**: Receive order information, package details, customer information
- **Integration Type**: REST API / Event-driven (Kafka)
- **Data Flow**:
  - Order placed → Order Service publishes event
  - Locker Service subscribes to order events
  - Package assignment triggered
- **Key Data**:
  - Order ID, Customer ID, Package dimensions, Delivery address, Preferred locker location

### 2. **Shipping Carriers**
- **Purpose**: Receive delivery updates, tracking information
- **Integration Type**: REST API / Webhooks
- **Data Flow**:
  - Carrier delivers package → Webhook notification
  - Locker Service receives delivery confirmation
  - Passcode generated and sent to customer
- **Key Data**:
  - Tracking number, Delivery status, Delivery timestamp, Carrier ID

### 3. **Payment Service**
- **Purpose**: Handle locker rental fees (if applicable), return processing fees
- **Integration Type**: REST API
- **Key Operations**:
  - Charge customer for extended storage
  - Process refunds for failed deliveries
  - Handle return shipping fees

### 4. **Notification Services**
- **Email Service**: Send delivery notifications, pickup reminders
- **SMS Service**: Send passcodes, pickup reminders
- **Push Notification Service**: Real-time updates to mobile app
- **Integration Type**: REST API / Message Queue

### 5. **Location Services**
- **Purpose**: Geocoding, distance calculation, location search
- **Integration Type**: REST API (Google Maps API / AWS Location Service)
- **Key Operations**:
  - Convert addresses to coordinates
  - Find nearby lockers
  - Calculate distances and ETAs

### 6. **IoT Gateway / Locker Hardware**
- **Purpose**: Direct communication with physical lockers
- **Integration Type**: MQTT / WebSocket / REST API
- **Key Operations**:
  - Send door open/close commands
  - Receive sensor data (door status, occupancy)
  - Health check and diagnostics
- **Protocol**: MQTT for real-time, low-latency communication

---

## Security Design

### 1. **Passcode Generation**

#### Algorithm
- **Format**: 6-8 digit numeric/alphanumeric code
- **Generation Method**:
  ```
  passcode = HMAC-SHA256(
    packageId + lockerId + lockerUnitId + timestamp + secretKey
  ).substring(0, 8).toUpperCase()
  ```
- **Properties**:
  - Cryptographically secure random generation
  - Unique per package-locker combination
  - Time-limited validity (default: 3 days)
  - One-time use (invalidated after successful pickup)

#### Storage
- **Database**: Store hashed version using bcrypt (cost factor: 12)
- **Cache**: Store encrypted passcode in Redis with TTL matching expiration
- **Encryption**: AES-256 encryption for passcode in transit

#### Validation Flow
```
1. Customer enters passcode
2. System retrieves passcode hash from database
3. Compare input with stored hash (bcrypt.compare)
4. Check expiration time
5. Check access attempt count (max 3 attempts)
6. Check if already used
7. If valid: Generate door open token (JWT, expires in 5 minutes)
8. Increment access attempt counter
9. On 3rd failed attempt: Lock passcode, notify customer
```

### 2. **QR Code Security**

#### Generation
- **Format**: JWT token embedded in QR code
- **Token Structure**:
  ```json
  {
    "packageId": "uuid",
    "lockerId": "uuid",
    "lockerUnitId": "uuid",
    "exp": "timestamp",
    "iat": "timestamp",
    "nonce": "random_string"
  }
  ```
- **Signature**: HMAC-SHA256 with secret key
- **Expiration**: 3 days from generation
- **Storage**: QR code URL stored in database, token generated on-demand

#### Validation
- Decode JWT token
- Verify signature
- Check expiration
- Validate package-locker association
- Check if package already picked up

### 3. **Authentication & Authorization**

#### API Authentication
- **Method**: OAuth 2.0 / JWT tokens
- **Token Types**:
  - Customer tokens: Long-lived (30 days), refreshable
  - Delivery personnel tokens: Short-lived (1 day)
  - Admin tokens: Short-lived (8 hours), MFA required

#### Authorization Levels
- **Customer**: Can only access their own packages
- **Delivery Personnel**: Can assign packages, generate passcodes
- **Admin**: Full access to all operations
- **Locker Hardware**: Device certificates for mutual TLS

### 4. **Data Encryption**

#### At Rest
- **Database**: AES-256 encryption for sensitive fields (passcodes, customer data)
- **Backups**: Encrypted backups with separate encryption keys
- **Key Management**: AWS KMS / HashiCorp Vault

#### In Transit
- **HTTPS/TLS**: All API communications over TLS 1.3
- **Internal Services**: mTLS for service-to-service communication
- **Locker Communication**: TLS with device certificates

### 5. **Fraud Prevention**

#### Rate Limiting
- Passcode validation: 3 attempts per 15 minutes
- API calls: 100 requests per minute per user
- Locker door operations: 5 attempts per hour per locker

#### Monitoring & Alerts
- Unusual access patterns (multiple locations, rapid attempts)
- Failed validation attempts tracking
- Geographic anomaly detection
- Device fingerprinting for suspicious activities

#### Access Control
- IP whitelisting for locker hardware
- Device certificate validation
- Time-based access windows (operational hours)

### 6. **Audit Logging**

#### Logged Events
- Passcode generation
- Passcode validation attempts (success/failure)
- Door open/close operations
- Package assignment and pickup
- Admin actions
- System errors and security events

#### Log Storage
- Centralized logging system (ELK Stack / CloudWatch)
- Retention: 90 days for operational logs, 7 years for audit logs
- Encryption and access controls on logs

---

## Scalability & Performance

### 1. **Database Scaling**

#### Sharding Strategy
- **Shard Key**: `lockerId` (geographic distribution)
- **Sharding Method**: Consistent hashing
- **Replication**: 3 replicas per shard (1 primary, 2 read replicas)
- **Benefits**:
  - Distribute load across multiple database instances
  - Geographic data locality
  - Independent scaling per region

#### Caching Strategy
- **Redis Cluster**: Multi-region deployment
- **Cache Layers**:
  1. **Locker Availability**: TTL 30 seconds, updated on every assignment
  2. **Passcode Validation**: TTL 5 minutes (door open token lifetime)
  3. **Locker Status**: TTL 10 seconds, real-time updates
  4. **Customer Package List**: TTL 5 minutes
- **Cache Invalidation**: Event-driven invalidation on state changes

#### Database Optimization
- **Indexes**:
  - `packageId` (primary key)
  - `lockerId + status` (composite index)
  - `customerId + status` (composite index)
  - `pickupDeadline` (for expiration queries)
  - `lockerId + lockerUnitId + status` (for availability queries)
- **Partitioning**: Partition packages table by `deliveredAt` date (monthly partitions)

### 2. **Application Scaling**

#### Microservices Architecture
- Independent scaling of each service
- Stateless services for horizontal scaling
- Service mesh for inter-service communication

#### Load Balancing
- **API Gateway**: Application Load Balancer (ALB)
- **Internal Services**: Network Load Balancer (NLB)
- **Load Balancing Algorithm**: Round-robin with health checks
- **Health Checks**: Every 30 seconds, 3 consecutive failures mark unhealthy

#### Auto-scaling
- **Metrics**: CPU utilization (70% threshold), request rate, queue depth
- **Scaling Policy**:
  - Scale up: Add 2 instances when threshold exceeded
  - Scale down: Remove 1 instance when below 30% for 5 minutes
  - Min instances: 2 per service
  - Max instances: 50 per service

### 3. **Message Queue Scaling**

#### Kafka Cluster
- **Partitions**: 10 partitions per topic for parallel processing
- **Replication Factor**: 3 (for high availability)
- **Consumer Groups**: Multiple consumer groups for different processing needs
- **Topics**:
  - `package-assigned`: Package assignment events
  - `package-delivered`: Delivery confirmation events
  - `package-picked-up`: Pickup confirmation events
  - `locker-status-updates`: Real-time locker status
  - `notification-events`: Notification triggers

### 4. **CDN & Edge Computing**

#### CDN
- **Purpose**: Serve static assets, QR codes, locker location data
- **Provider**: CloudFront / Cloudflare
- **Caching**: 24-hour TTL for static assets, 5-minute TTL for dynamic content

#### Edge Computing
- **Locker Proximity**: Edge locations near locker clusters
- **Benefits**: Reduced latency for door operations, offline capability
- **Use Cases**: Local caching, failover support

### 5. **Performance Targets**

| Operation | Target Latency | Throughput |
|-----------|---------------|------------|
| Locker Search | < 200ms | 10,000 req/s |
| Package Assignment | < 500ms | 5,000 req/s |
| Passcode Generation | < 100ms | 20,000 req/s |
| Passcode Validation | < 150ms | 15,000 req/s |
| Door Open Command | < 300ms | 8,000 req/s |
| Locker Status Query | < 100ms | 50,000 req/s |

---

## Reliability & Availability

### 1. **High Availability**

#### Multi-Region Deployment
- **Primary Regions**: US-East, US-West, EU-West, AP-Southeast
- **Active-Active**: All regions serve traffic
- **Data Replication**: Cross-region replication with eventual consistency
- **Failover**: Automatic failover with DNS-based routing (Route 53)

#### Service Redundancy
- **Minimum Instances**: 2 instances per service (different availability zones)
- **Database**: Multi-AZ deployment with automatic failover
- **Message Queue**: 3-node cluster across availability zones

### 2. **Fault Tolerance**

#### Circuit Breaker Pattern
- **Implementation**: Hystrix / Resilience4j
- **Threshold**: 50% failure rate over 10 requests
- **Recovery**: Half-open state after 60 seconds
- **Fallback**: Return cached data or default responses

#### Retry Strategy
- **Exponential Backoff**: Initial delay 100ms, max delay 5 seconds
- **Max Retries**: 3 attempts for transient failures
- **Idempotency**: All operations are idempotent (unique request IDs)

#### Graceful Degradation
- **Locker Unavailable**: Suggest alternative lockers
- **Database Slow**: Serve from cache with stale data warning
- **Notification Failure**: Queue for retry, don't block main flow

### 3. **Disaster Recovery**

#### Backup Strategy
- **Database Backups**: Daily full backups, hourly incremental backups
- **Backup Retention**: 30 days for daily, 7 days for hourly
- **Backup Storage**: S3 with cross-region replication
- **Recovery Time Objective (RTO)**: 4 hours
- **Recovery Point Objective (RPO)**: 1 hour

#### Disaster Recovery Plan
1. **Detection**: Automated monitoring alerts
2. **Assessment**: Determine scope and impact
3. **Failover**: Route traffic to healthy region
4. **Recovery**: Restore from backups, verify data integrity
5. **Communication**: Notify stakeholders, update status page

### 4. **Monitoring & Alerting**

#### Key Metrics
- **Availability**: 99.9% uptime target
- **Error Rate**: < 0.1% of requests
- **Latency**: P50, P95, P99 percentiles
- **Throughput**: Requests per second
- **Database**: Connection pool usage, query performance
- **Cache**: Hit rate, eviction rate

#### Alerting
- **Critical**: Service down, database unavailable, > 1% error rate
- **Warning**: High latency (P95 > 500ms), cache hit rate < 80%
- **Info**: Deployment notifications, scaling events

#### Tools
- **Monitoring**: CloudWatch / Prometheus + Grafana
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Tracing**: AWS X-Ray / Jaeger for distributed tracing
- **APM**: New Relic / Datadog for application performance

### 5. **Data Consistency**

#### Consistency Models
- **Strong Consistency**: Package assignment, passcode generation (synchronous)
- **Eventual Consistency**: Locker availability updates (asynchronous, acceptable delay)
- **Read-After-Write**: Customer can immediately see assigned locker (read from primary)

#### Conflict Resolution
- **Optimistic Locking**: Version numbers for concurrent updates
- **Last-Write-Wins**: For non-critical updates (locker status)
- **Application-Level**: Business logic handles conflicts (e.g., double assignment prevention)

---

## Technology Stack

### Backend Services
- **Language**: Java (Spring Boot) / Go / Node.js
- **Framework**: Spring Cloud / Go Microservices / Express.js
- **API Gateway**: AWS API Gateway / Kong / Zuul
- **Service Mesh**: Istio / AWS App Mesh

### Databases
- **Primary Database**: PostgreSQL (sharded) / Amazon RDS
- **Cache**: Redis Cluster / ElastiCache
- **Search**: Elasticsearch (for locker search by location)
- **Time-Series**: InfluxDB (for locker metrics)

### Message Queue
- **Primary**: Apache Kafka / Amazon MSK
- **Alternative**: RabbitMQ / Amazon SQS (for simple queues)

### Infrastructure
- **Cloud Provider**: AWS / GCP / Azure
- **Container Orchestration**: Kubernetes / ECS
- **Container Registry**: Docker Hub / ECR
- **CI/CD**: Jenkins / GitLab CI / GitHub Actions

### Monitoring & Logging
- **Monitoring**: Prometheus + Grafana / CloudWatch
- **Logging**: ELK Stack / CloudWatch Logs
- **Tracing**: Jaeger / AWS X-Ray
- **APM**: New Relic / Datadog

### Security
- **Secrets Management**: AWS Secrets Manager / HashiCorp Vault
- **Key Management**: AWS KMS
- **Certificate Management**: AWS Certificate Manager
- **WAF**: AWS WAF / Cloudflare

### IoT / Hardware Communication
- **Protocol**: MQTT (for locker communication)
- **Broker**: AWS IoT Core / Mosquitto
- **Device Management**: AWS IoT Device Management

---

## Additional Considerations

### 1. **Locker Assignment Algorithm**

#### Optimal Locker Selection
```
Algorithm: Best-Fit with Proximity
1. Filter lockers by:
   - Customer's preferred location (radius: 5km)
   - Available units matching package size
   - Operational status (ACTIVE)
   - Within operational hours

2. Score each locker:
   - Distance from customer: weight 40%
   - Availability (more units = better): weight 30%
   - Historical reliability: weight 20%
   - Customer preference (if returning customer): weight 10%

3. Select top 3 candidates
4. Assign to highest scoring locker
5. Reserve locker unit (optimistic locking)
6. If reservation fails, try next candidate
```

#### Size Matching
- **Package Size Calculation**: `max(length, width, height)`
- **Size Categories**:
  - SMALL: < 30cm
  - MEDIUM: 30-60cm
  - LARGE: > 60cm
- **Flexibility**: Medium package can use Large locker if Medium unavailable

### 2. **Package Expiration & Cleanup**

#### Expiration Policy
- **Default Pickup Window**: 3 days from delivery
- **Reminders**: Day 1 (delivery confirmation), Day 2 (reminder), Day 3 (final reminder)
- **After Expiration**: 
  - Package returned to carrier
  - Customer notified
  - Locker unit marked available

#### Cleanup Process
- **Scheduled Job**: Daily at 2 AM
- **Query**: Find packages with `pickupDeadline < now() - 1 day` and `status = DELIVERED`
- **Actions**:
  1. Update package status to EXPIRED
  2. Notify customer and carrier
  3. Generate return label
  4. Mark locker unit as available
  5. Schedule pickup by carrier

### 3. **Multi-Tenancy Support**

#### Carrier Support
- **Amazon Logistics**: Primary carrier
- **Third-Party Carriers**: UPS, FedEx, DHL
- **Carrier-Specific Features**:
  - Custom tracking integration
  - Carrier-specific notifications
  - Different expiration policies

#### Isolation
- **Data Isolation**: Carrier ID in all tables
- **API Isolation**: Carrier-specific API keys
- **Rate Limiting**: Per-carrier quotas

### 4. **Analytics & Reporting**

#### Key Metrics
- **Operational**:
  - Packages delivered per day
  - Average pickup time
  - Locker utilization rate
  - Failed access attempts
- **Business**:
  - Customer satisfaction scores
  - Return rate
  - Revenue per locker
  - Cost per delivery

#### Reporting
- **Real-Time Dashboard**: Grafana dashboards
- **Batch Reports**: Daily/weekly/monthly reports
- **Data Warehouse**: ETL to data warehouse (Redshift / BigQuery)
- **BI Tools**: Tableau / Looker integration

---

## Summary

This HLD covers:
✅ **High-Level Architecture**: Microservices-based, event-driven architecture
✅ **Scalability**: Sharding, caching, auto-scaling, CDN
✅ **Integration Points**: Order system, carriers, payment, notifications, IoT
✅ **Security**: Secure passcode generation, encryption, fraud prevention, audit logging
✅ **Reliability**: Multi-region deployment, fault tolerance, disaster recovery
✅ **Performance**: Sub-200ms API responses, high throughput
✅ **Data Models**: Comprehensive entity designs
✅ **API Design**: RESTful APIs with clear contracts

The design supports millions of lockers, handles peak loads, ensures security through cryptographic passcode generation, and provides high availability through multi-region deployment and redundancy.

