Coding 
	•	converting a pre-order tree traversal to a post-order traversal of a BST.
	•	Problem: implement a least recently used (LRU) cache
	•	Consider 2 states separated by a river. Each state has some storage units each holding a single unique entity. During distress, the entities from state A needs to be moved to state B, and hence the village administrators of both the states decide to build bridges between the storage entity containing the same entity. Note that the bridges are to built in such a fashion that no two bridges cross each other. You are tasked with the responsibility of building those bridge and are expected that your design maximises the number of bridges that can be build.
	•	. Multi-source BFS Problem
Given an M × N matrix of integers whose each cell can contain a negative, zero, or a positive value, determine the minimum number of passes required to convert all negative values in the matrix positive.
Only a non-zero positive value at cell (i, j) can convert negative values present at its adjacent cells (i-1, j), (i+1, j), (i, j-1), and (i, j+1), i.e., up, down, left and right.
	•	. Maximum Product Subarray Problem
Given an integer array nums, find the contiguous subarray within an array (containing at least one number) which has the largest product.
Input: [2,3,-2,4] Output: 6 Explanation: [2,3] has the largest product 6.
Input: [-2,0,-1] Output: 0 Explanation: The result cannot be 2, because [-2,-1] is not a subarray

6.You are given a linked list where each element in the list is a node and have an integer data. You need to    add 1 to the number formed by concatinating all the list node numbers together and return the head of the modified linked list.Note: The head represents the first element of the given array.Input: LinkedList: 4->5->7 Output: 4->5->8 7: Given a string str and an integer k, the task is to reduce the string by applying the following operation any number of times until it is no longer possible:Choose a group of k consecutive identical characters and remove them from the string.Finally, print the reduced string. 

8: Q1-* Design a data structure which can do following operations in O(1) bool insert(T val)bool delete (T val)T deleteRandom()Q2-Given an integer array of size n, find all elements that appear more than ⌊ n/3 ⌋ times.Example 1:Input: nums = [3,2,3]Output: [3]**/

9.Elevation Trail FinderIn a mountain hiking network, each checkpoint records the elevation CHANGE to reach it from the previous checkpoint. Given a target elevation change, find the number of possible trail segments where the total elevation change equals the target value.Rules:- You can only move forward through the checkpoints (parent to child)- A valid trail segment can start and end at any checkpoints (as long as they're connected)- A postive value demotes hiking climb-up and negative value shows hiking climp-down - The sum of elevation changes in the segment must equal the target valueExample: Target Elevation Change = 7 meters
10. In a competitive tournament, each player is assigned a unique skill score, and matches are organized in the form of a binary tree. In every match, the player with the higher score wins and advances to the next round. Thus, each internal node in the tree stores the maximum of its two children. All players are represented as leaf nodes, and every node in the tree has either 0 or 2 children (i.e., it's a full binary tree).
The root of the tree holds the score of the overall winner—the player with the highest score. Your task is to find the second most skilled player in the tournament—that is, the leaf node with the highest score less than the root value. If no such second-best player exists, return -1.
Example:
     9
   /   \
  9     8
 / \   / \
4   9 8   6
11. There are a total of numCourses courses you have to take, labeled from 0 to numCourses - 1. You are given an array prerequisites where prerequisites[i] = [ai, bi] indicates that you must take course bi first if you want to take course ai.
For example, the pair [0, 1], indicates that to take course 0 you have to first take course 1.
Return the ordering of courses you should take to finish all courses. If there are many valid answers, return any of them. If it is impossible to finish all courses, return an empty array.
Example 1:
Input: numCourses = 2, prerequisites = [[1,0]] Output: [0,1] Explanation: There are a total of 2 courses to take. To take course 1 you should have finished course 0. So the correct course order is [0,1].
Example 2:
Input: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]] Output: [0,2,1,3] Explanation: There are a total of 4 courses to take. To take course 3 you should have finished both courses 1 and 2. Both courses 1 and 2 should be taken after you finished course 0. */
Candidate understood the question, Candidate have provided the optimal approach (Topological sort + BFS traversal). Candidate was able to stipulate the TC correctly. O(numCourses + size(prereq)).
vector<int> courseOrdering(int numCourses, vector<vector<int>>& prereq) { vector<vector<int>> adj(numCourses); vector<int> indegree (numCourses, 0);


12. Find k closest elements to X in a sorted array.Input: K = 4, X = 35arr[] = {12, 16, 22, 30, 35, 39, 42, 45, 48, 50, 53, 55, 56}Output: 30 39 42 45

13. Design and implement a LogProcessor class that processes server logs. 
    Each log entry contains a timestamp (in milliseconds) and a message. 
The class should have the following features:
*Method to add new log entries
*Method to get all logs within a specific time window
*Method to get the most frequent message in the last N milliseconds

14. Given a string with repeated characters how can you rearrange characters so that no two adjacent characters are equal.
aabbbcdeefgagbbbcdeefaagbbbcdeefg
15: Question: Maximum value in k sliding window
16. Marking empty plots to X if covered by all stones.
17. Car fleet question
18. Overlapping meetings
19. meeting room allocation problem.





Design (LLD)1 design a bus booking app system
User can login and have a profile - includes contact, payment, destination/seating preference etc User can search/browse for tickets - Given date / from / to and #seats - includes searching, filtering, sorting etc User can block x seats (say max 10) for 20 mins User can book x seats (say max 10) for upcoming journey User should be able to complete payment successfully - For simplicity, assume there is a unified ASYNCH payment aggregator that can be invoked by your system. User can cancel booking upto 2 hours before journeyUser can modify a booking before 48 hours - Add/reduce seats or change seats only User can use App (Android/iOS) or Website
2: Design a platform for devs to create System Designs (Pippin - Did not explicitly mention this name)
3: Design API contracts and data schemas for converting e-commerce platform listings (Flipkart, Meesho, Myntra) to Amazon format. APIs: IdentifyImageCompetitor, GetMappings. Requirements: scalability across marketplaces, sellers, platforms.

4: Design a parking lot
	•	Large parking lot with multiple entries and exits
	•	At entry, provide the ticket with spot id
	•	When vehicle exits the parking payment should be made
	•	Payment is decided by parking time and slot type
	•	There are different parking slots for different vehicle. (Car, Bus, and Motorcycle)
5: Design a routing module for a call center business
6.Design a system like Google notes (for Google/Outlook account) - personal note taking, single account ownership.Single account Multimedia data attachment - pictures/videos/links onlyNotes category Multiple devicesNo collaboration Enable sharing of notes (read-only)Expectations:Define operationsDefine DB models and choicesDefine auth systemDefine sync system
7. designing a package manager solution
8. design a parking lot system that can accommodate different types of vehicles (car, motorcycle, truck) with different parking spot sizes. The system should track availability, handle entry/exit, and calculate fees."




HM Design (HLD)1. system design for building redbus kind of bus book application.
2: Design Book Recommendation system
3: Design a Notification service, for an application like Instagram?
4: How would you design a notification service (like email/SMS/push)?
5: to designing a text editor system
6: continuous replication of data store
7. Design Amazon eCommerce Site
	•	User should be able to view products
	•	User should be able to add products to cart
	•	User should be able to search the products
	•	User should be able to place an order from cart
8.Video streaming service (like Netflix/PV).
9. Design a website where we collect some user information and then use that to get home loan quotes from multiple banks and then display it to the user so they can view comparisons.
10. HLD was designing a ecommerce service like flipkart
11. design a real-time document collaboration tool that allows users to view (~10M concurrent users), share URLs (with access-controls) and allow edits (~1k concurrent edits) while handling collisions/conflicts.





Deliver Results:
1: Tell me about a time when you failed to deliver. What did you learn from it?
2: Tell me about a time when you or your team were more than half way to meeting a goal when you realized it may not be the right goal or may have unintended consequences. What was the situation? What did you do? What was the outcome? Looking back, would you have done anything differently?
3: Give me an example of a time when you were able to deliver an important project under a tight deadline. What sacrifices did you have to make to meet the deadline? How did they impact the final deliverable? What was the final outcome?



Invent & Simplify
	•	How was the problem identified? How did you solve it? What were your proposals/approach? What was the ground work? How did you convince your PM/lead ?

Ownership –
 Let's discuss about the recent tech challenge that you solved?
What is the Tech complexity involved?


Bias for Action
Tell me about a time when you had to make a decisions quickly but needed to gather diverse perspectives from those on your team.
Customer Obsession
Tell me about a time when you went above and beyond for a customer. Why did you do it? How did the customer respond? What was the outcome?


Dive Deep
Tell me about a situation that required you to dig deep to get to the root cause. How did you know you were focusing on the right things? What was the outcome?
2: Tell me about a time when you were trying to understand a complex problem on your team and you had to dig into the details to figure it out. Who did you talk with or where did you have to look to find the most valuable information? How did you use that information to help solve the problem?
3: Tell me about a problem you had to solve that required in-depth thought and analysis. How did you know you were focusing on the right things? What was the outcome?

Insist on the Highest Standards*
Describe a time when you upheld your standards around quality/customer service, despite pressure to do otherwise. Who was your customer? What was the result?
Tell me about a time when you had to make a decision between standards and delivery. What tradeoffs did you have to make? What was the outcome? Knowing what you know now, would you have done anything differently?

Tell me about a time when you were unsatisfied with the way things were in your team or organization. What did you do to change it, if anything? What was the impact? Would you do anything differently in the future?

Have Backbone; Disagree and Commit **Question**: Tell me about a time when you strongly disagreed with your manager or peer on something you considered very important to the business. What was it and how did you handle it? Knowing what you know now, would you do anything differently?

Learn and Be curious
Describe a time when you took on work outside of your comfort area. How did you identify what you needed to learn to be successful? How did you go about building expertise to meet your goal? Did you meet your goal?

Earn Trust
Give me an example of a time when you were not able to meet a commitment. What was the commitment and what were the obstacles that prevented success? What was the impact to your customers/peers and what did you learn from it?
