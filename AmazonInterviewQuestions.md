Amazon

	•	DSA

Given a Binary 2D matrix, where each row is sorted. Find the row which has the maximum number of ones.
Group Anagrams LeetCode-49.


	•	Question 1: Find a connecting path between flights (flight booking system scenario).

Follow-up 1: Add weights (costs) → used Dijkstra’s Algorithm.
Follow-up 2: Handle to → from direction → made bidirectional graph changes.


	1	Range query based problem - return subarray that sums to 0
I gave working code

Prority Queue based problem - given 2 sorted lists and integer k, return first k pairs with least/mininum sums, in increasing order.

https://leetcode.com/problems/word-break/description/

Median of a stream of integers-DSA



https://leetcode.com/problems/evaluate-division/description/
https://leetcode.com/problems/gas-station/description/


LRU cache

Round 3: DSA:

a) https://leetcode.com/problems/find-median-from-data-stream/description/

b) https://leetcode.com/problems/first-missing-positive/description/

Longest valid parenthesis

problem similar to Dungeon game
Quick Sort
Remove duplicates from array - DONE
	1	https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/

Intead of Binary if it is N array Tree




Q1. Binary Tree Validation

Given a list of TreeNode objects (val, left, right), determine whether they form a valid binary tree.
Example:
[TN(1, 2, 3), TN(2, None, None), TN(3, None, None)] → True

🔹 It seems simple, but it’s a very elegant question.
🔹 I started from scratch — defining classes, clean variable names, modular functions, and explained everything as I went.

Q2. Drone Delivery Route

Problem described an array representing drone positions. I was asked to model an efficient delivery tracking logic.





Easy/Medium level questions.

Range query based problem - return subarray that sums to 0
I gave working code
Prority Queue based problem - given 2 sorted lists and integer k, return first k pairs with least/mininum sums, in increasing order.
I gave closely working code but missed a corner case.

DSA-First Negative element in window of size K

	1	Coding question 1 : Given an array, arr[] of rod lengths, weld all rods into a single rod with the minimum total cost.
The cost to weld two rods is the sum of their lengths.
Input: arr[] = [4, 3, 2, 6] Output: 29
Coding question 2 : You are given an array balls where balls[I] is the weight of the ith ball,
and an infinite number of boxes where each box can carry a maximum weight of limit.
Each box carries at most two balls at the same time, provided the sum of the weight of those balls is at most limit.
Return the minimum number of boxes to carry every given ball.
Example 1:
Input: balls = [1,2], limit = 3
Output: 1
Explanation: 1 box (1, 2)
Lastly she asked me to write pseudocode for any sorting algo and i wrote code of Merge sort(As i solved both the questions in 45 mins in second round)
https://leetcode.com/problems/longest-happy-prefix/description


https://leetcode.com/problems/remove-duplicate-letters/description/
https://leetcode.com/problems/maximum-subarray-sum-with-one-deletion/description/
https://leetcode.com/problems/basic-calculator/description/

https://blagovdaryu.hashnode.dev/ok-lets-trie-t9-in-python



https://leetcode.com/problems/bus-routes/description/



https://leetcode.com/problems/task-scheduler/description/

https://leetcode.com/problems/split-array-largest-sum/description/

https://leetcode.com/problems/reconstruct-itinerary/

https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string-ii/description/

https://leetcode.com/problems/cheapest-flights-within-k-stops/description/ - DONE

https://leetcode.com/problems/copy-list-with-random-pointer/description/

https://leetcode.com/discuss/post/1000864/amazon-sdeii-onsite-patient-zero-by-anon-ui1z/
Burning Tree Problem
https://leetcode.com/problems/minimum-number-of-vertices-to-reach-all-nodes/description/ (similar) - DONE


https://leetcode.com/problems/01-matrix/description/
https://leetcode.com/problems/subarray-sum-equals-k/description/ DONE
https://leetcode.com/problems/maximum-product-subarray/description/ Logic Done , code once


	•	DSA: Implement following two methods:

getToken() -> Marks the lowest available positive integer as occupied and returns it.
returnToken(int token) -> Frees a previously occupied token.
DSA: Alex starts with a score of 0 and wants to reach a given target score t. He has two options to increase his score:
Ask Sam for help: Adds +1 to the current score.
Solve by himself: Doubles (×2) the current score.
Return the minimum number of times Alex needs sam's help to reach the target score from 0.
https://leetcode.com/problems/broken-calculator/description/

Screening - Was asked a question regarding assigning a locker to a package. From what I remember the lockers can be small, medium, large.

Apparently we won't have all packages at once. Which means any size of any package can come any time. Find the best possible locker for every package.


House robber, given island of 0's and 1's count min 0's that could be converted to 1's such that in last only 2 islands were left

Sum of numbers in a single linked list. And, scenario for negative numbers (which i was again not able to solve completely). He mentioned to solve without creating any list or string.

You need to buy monitors for m desks. Each desk can have at most 2 monitors. You’re given a list of monitor prices, and for each desk, the total price of monitors should not exceed a given budget X. Find out how many monitors you can buy.



Count Square Submatrices with All Ones – LeetCode

1)https://leetcode.com/problems/even-odd-tree/description/

2)Monotonic stack question

1)Another monotonic stack question

2)you can remove atmost k elements in an array (can contain -ve elements). Find the maximum acheivable sub array sum.

	•	Problem 1: Focused on finding a peak element in an array. The question had several non-trivial variations and extensions, leading to an in-depth discussion lasting around 35–40 minutes.

Problem 2: Related to checking if a binary tree is height-balanced. Again, the problem was not straightforward and required a nuanced approach.


Code- 	•	the problem was about creating a service that checks the heartbeat of other services (think monitoring or health checks for microservices). The interviewer was interested in how I structured my approach and the trade-offs I considered.





Bar Raiser DSA - You are designing a lottery system for Amazon. All customers who placed orders between 1 usd to 100 usd are automatically part of this lottery system. A person who paid 10 usd should have more chances of winning than a person who paid 1 usd.

Given a list of customers, the amount they paid return the top K winners. Not that winners can be duplicate in the list.
https://leetcode.com/problems/random-pick-with-weight/

Bar Raiser DSA - 

Given two integers n and m, find all the crypto numbers in the range [n, m]. A number is called a crypto number if all adjacent digits have an absolute difference of 1.
Example:
Input: n = 0, m = 15
Output: 0 1 2 3 4 5 6 7 8 9 10 12
Input: n = 20, m = 25
Output: 21 23
https://leetcode.com/problems/max-consecutive-ones-iii/description/


Bar Raiser DSA - Given an encoded string; output decoded string. Eg: a3[b2[c]] => abccbccbcc. You get this by expanding innermost bracket first
DSA: Stack-based problem – Asteroid Collision (LeetCode Medium)

DSA
Find Max Path Sum in Binary Tree (including negative values)
Follow-up: Print the path as well

https://leetcode.com/problems/course-schedule-ii/description/



The expectation was to list down the requirements, list down core entities with attributes and behaviour and then write code for one or two features. Proper data type for attributes is important

Design Logger system with filtering functionality LLD
Vending Machine LLD, follow up on refilling

Round 2 (LLD)

Design a Restaurant Booking System.
He wanted to know the classes/entities (Table, Booking etc), APIs and database schema.



LLD -> Split wise design and focus on Currency conversion

lld Design Movie Booking System
HLD-Amazon Locker system (See AmazonLocker_HLD.md for comprehensive design covering architecture, scalability, integration points, and security including passcode generation)
LLD Design an online food delivery system like Swiggy/Zomato.

Asked to design a rate-limiting system.
LLD- 	•	Design file storing system like S3.

Resume upload and download functionality incase of network failure
Focus: Low-Level Design (LLD) for a Seller Experience application.
The interviewer presented a comprehensive set of requirements, and the discussion revolved around designing entities and system components while justifying each design decision.
The session was very detailed, and the interviewer challenged design choices rigorously.


LLD + LP

Design Task: IRCTC Booking System (Railway Reservation System)

Not trivial. Time was limited. I couldn’t complete the entire flow but broke it down:

Showed how I would model trains, stations, routes
Focused on core booking module and conditions

LLD for a DNS resolver with a health check. Follow-up: support TTL and fast on reads.


I  was asked about how I code "seat booking system"

Question: Imagine Airplane reservation system where users choose flight, timings, no of seats, passenger details etc to book a flight. Now we are at seat booking stage. How would you allocate and book seats? Tell me which data structure you use and Write the code.

Initial 5 mins among 20 mins went for clarifications.

Do seats be reserved side by side ? (Yes, first priority is side by side, if not random seat allocation)
Do users get to choose which seat ? (No, for now, seats allocated by system)
Is the reservation data available? (Assume you have an object in the input which has all the reservation details)
Folks! you have 15 mins left. How will you go about this?

This looks like a mix of design + DSA with 15 mins time constraint.



Round 3 (Hiring Manager/HLD)

Design Amazon shopping cart. The focus was handling inventory for multiple booking buying things at same time.

The interviewer wanted a perfect answer directly, instead of iterating and reaching on a solution. So, the first solution must be the perfect one. I bombed the interview big time.



Google drive HLD, dropbox, S3


HLD- Design a URL shortener
Design a system HLD which provides route map to pickup from huge number of Stores (Each store has a pickup time and is linked to a single warehouse).

There can be other constraints like return the stores within certain radius of warehouse.

High-Level Design (HLD) of a Payment Service.

HLD- 	•	Designed a chat application with video messaging capabilities, allowing users to share videos and receive video replies from friends.


	1	System Design Round (Hiring Manager)

Started with some questions about Amazon's Leadership Principles (LPs).
The interview was scenario-based, and the main topic was database design.
I was asked to implement a feature and design a database for that feature. The interviewer was really focused on how I structured the system and ensured scalability, reliability, and performance.

Design Question: Twitter with some custom requirements

Design question:

Assume you are creating order like all items in the cart are available and you checked out.

What happens now? Can you show a high level diagram?

10 mins later

Can you show how code looks like in order service?



LLD-
Define an API to search through reviews and their comments. This API Should
support both the customer facing features in the Amazon.com website but should support more complex use cases for Amazon Internal Analytics.

Focus on 2 use cases at first:

Find all reviews/comments matching a search text.
Find all reviews/comments written in a particular Language.
Keep in mind that these are just 2 use cases and that the API should be able to support

Design the classes and/or interfaces.
Implement base use cases


HLD - reviews and ratings section of e-commerce product page.
HLD 	•	A user can have 10 devices maximum. User does an action of turning off light with one device. The action done should be communicated to the rest of devices of the user. Basically design a sync service to maintain all devices are in the same state.



HLD A user can have 10 devices maximum. User does an action of turning off light with one device. The action done should be communicated to the rest of devices of the user. Basically design a sync service to maintain all devices are in the same state.


Design flightradar24.com. HLD
	•	30 mins - HLD
A user can have 10 devices maximum. User does an action of turning off light with one device. The action done should be communicated to the rest of devices of the user. Basically design a sync service to maintain all devices are in the same state


High-Level Design (HLD)
Design Netflix (System Design)


LLD - Consider there are differnt types of alexa devices available. One with audio, one with screen, one with audio and screen. These devices may have a battery or may not. Battery devices will have battery percentage. Both battery and non battery devices can be put charging. The task is to show the battery percentage. Include a show methond and that method should show the current battery percentage if it has a battery. If not just say, battery not available. You should also say whether its currently charging or not. There will four statements to print show method like Charging and battery percentage, charging and no battery, just battery percent and no battery.


System design for Twitter: Consistent tweet write with HA, followers list, timeline, and consistent tweet ID support. Follow up: support 5MB video with tweet. Topics: NoSql vs SQL, Fast write DB (LSM tree vs BTree, cassandra internal), Consistent Hashing (tweet id generation), read-after-write consistency, geo load balancer, Sharding (Partition) vs Replication, Skewed partition issue (celebrity issue).


	•	Round 4: LLD: "Design an event forwarding framework where event generated from a system(s) is required to be consumed by another system(s)."
So, question was like event producer and consumer, with batch processing and some event processing can take lot of time, events can fail and shouldn't block other events.

Low-Level Design (LLD)
Multi-level Cache System

LLD  -Design a flexible music playlist system — create and manage playlists, handle song playback, etc.

Round 1 - DSA - 1 hard sliding window + precomputation, 1 tree based question

Round 2 - LLD - Design rate limiter as a library to use in service - designed and wrote the full code

Round 3 - HLD - Add a feature to YouTube to view the count of viewers on a recorded video, and in case of live streaming- after architecture design the interviewer asked questions like how to ensure consistency among different regions, how to handle 1 billion requests per second, etc

Round 4 bar raiser - DSA - 1 hard dp problem with a single agent, follow up multi agent dp problem - this round went for 1.5hrs along with 30mins spent on LPs




LLD-You are talking to a support chat system. Chat is assigned to support center by some routing algorithm. There is L1 support, if all L1 are busy then support should assined to L2, if all L2 are busy then support should assigned to Supervisor(S), If all S are busy then you should wait to a queue until any of L1/L2/S are free.

You can anytime preempt and directly can talk to S, again if S are busy then you should wait to a queue. Preempted users only wait for S.

Administrator can switch priority of preempt users and normal users, it means you will be assigned to supervisor by administrative rule, suppose for today the priority is preempted user will get S first.

And after all, a Feedback form will release to a user, and user can provide feedback - select STAR between 1 to 5 for that L1/L2/S support.

I wanted to understand how you guys solve this, so that I can see what are the different way we can solve it. Also, useful for your next amazon LLD.



Bar Raiser

LFU Cache
Reconstruct Itinerary

Round 4 (Bar Raiser/ Problem Solving)
In a social group of n people labeled from 0 to n - 1,friendships are being formed over time.
You are given an array logs, where each log entry logs[i] = [timestamp_i, x_i, y_i]
represents that persons x_i and y_i will become friends at time timestamp_i. Each friendship is transitive.
For millions of such datapoint, find the earliest timestamp, at which all people become friends.


Round 1: DS/Algo + LP (Leadership Principles)

Coding Questions:

Split Array Largest Sum – Solved successfully.

A variation of topological sort: Tasks can run in parallel with a constraint of at most k tasks at a time – I attempted this but missed an important condition.



Round 2: System Design + LP

Design Question: Design a scalable version of WhatsApp covering:

One-on-one chat

Group chat

Last seen functionality


Round 3: LLD (Low-Level Design) + LP

Design Task: Build a custom logging library with features like:

Log levels

File handler

Filtering support




	•	Round 1: Hiring manager: Discussion about the project and LLD for a DNS resolver with a health check. Follow-up: support TTL and fast on reads.

Round 2: System design for Twitter: Consistent tweet write with HA, followers list, timeline, and consistent tweet ID support. Follow up: support 5MB video with tweet. Topics: NoSql vs SQL, Fast write DB (LSM tree vs BTree, cassandra internal), Consistent Hashing (tweet id generation), read-after-write consistency, geo load balancer, Sharding (Partition) vs Replication, Skewed partition issue (celebrity issue).
Round 3: DSA:
a) https://leetcode.com/problems/find-median-from-data-stream/description/
b) https://leetcode.com/problems/first-missing-positive/description/
I was able to solve (a) with most optimal approach and (b) with TC: O(n) and SC: O(n). Space complexiy expected was O(1).
Round 4: LLD: "Design an event forwarding framework where event generated from a system(s) is required to be consumed by another system(s)."
So, question was like event producer and consumer, with batch processing and some event processing can take lot of time, events can fail and shouldn't block other events.




LLD-
Amazon Warehouses Team uses a software to sort all the incoming online orders based on their priority and
stores the information in a database.
This information is made available to the packaging system which continuously picks the order
with the highest priority and packages it for delivery.

The OrderSortingService has the following functional requirements:

Support adding new orders continuously coming in from amazon.com.
Support getting the order with the highest priority.
Store the incoming orders.
Need to write the code in OOP's way. All the layers required like controller, repository, service.




Round 1: Online Assessment in Hackerrank

Round 2: LLD

Consider there are differnt types of alexa devices available. One with audio, one with screen, one with audio and screen. These devices may have a battery or may not. Battery devices will have battery percentage. Both battery and non battery devices can be put charging. The task is to show the battery percentage. Include a show methond and that method should show the current battery percentage if it has a battery. If not just say, battery not available. You should also say whether its currently charging or not. There will four statements to print show method like Charging and battery percentage, charging and no battery, just battery percent and no battery.

Expectation is to write interface-driven code using appropriate design patterns
Round 3: DSA & Problem Solving

You need to find the height of a tree given its parent-child relationship in an array where each index represents a node, and the value at that index represents its parent. The root node has a value of -1.
Input: [4, 3, 0, 6, 6, 3, -1, 0]
Output: 4
Customers arrive at different times,
and each customer has a different number of items to scan, which determines how long they take at the checkout counter.
The store has only one checkout counter, meaning it can serve only one customer at a time.
The checkout system follows these rules:
If no customers are waiting, the counter remains idle.
When the counter is free and multiple customers are waiting, it serves the customer with the fewest items first (shortest checkout time).
If two customers have the same number of items, the one who arrived first is served first.
Once a checkout begins, it must be fully completed before moving to the next customer.
The counter instantly moves to the next available customer once the current checkout finishes.
Input :
You are given an integer n representing the number of customers and a 2D integer array customers, where:
customers[i] = [arrivalTimeᵢ, checkoutDurationᵢ]
Output :
Return an integer array of size n, representing the order in which customers will be served.
Round 4: HM & HLD

30 mins - LP questions
30 mins - HLD
A user can have 10 devices maximum. User does an action of turning off light with one device. The action done should be communicated to the rest of devices of the user. Basically design a sync service to maintain all devices are in the same state.
Round 5: Bar Raiser (DSA & Problem Solving)

Given two integers n and m, find all the crypto numbers in the range [n, m]. A number is called a crypto number if all adjacent digits have an absolute difference of 1.
Example:
Input: n = 0, m = 15
Output: 0 1 2 3 4 5 6 7 8 9 10 12
Input: n = 20, m = 25
Output: 21 23
https://leetcode.com/problems/max-consecutive-ones-iii/description/