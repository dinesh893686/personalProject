1. What Is an Array?
An array is a contiguous block of memory holding elements of the same type. You can access any element in constant time by its index.

2. Array Types in Modern C++

int a[5];           // uninitialized
int b[5] = {1, 2};  // {1,2,0,0,0}
std::array<T,N> (fixed-size container)


#include <array>
std::array<int,5> arr = {1,2,3,4,5};
std::vector<T> (dynamic array)


#include <vector>
std::vector<int> v;           // empty
v.push_back(42);              // append
std::vector<int> v2(5, 0);    // {0,0,0,0,0}


3. Declaration, Initialization & Access
int A[4] = {10,20,30,40};

// std::array
std::array<int,4> B = {10,20,30,40};

// std::vector
std::vector<int> C = {10,20,30,40};
Access: A[i], B[i], C[i] (0 ≤ i < size)

Iterate:

for(int x : C)      // ranged-for
  std::cout << x;



4. Common Operations & STL Algorithms

Operation	C-style / std::array	std::vector / <algorithm>	Complexity

Access element	A[i]	v[i]	O(1)

Traverse	manual loop	std::for_each, ranged-for	O(n)

Sort	—	std::sort(v.begin(), v.end())	O(n log n)

Reverse	—	std::reverse(v.begin(), v.end())	O(n)

Sum of elements	manual accumulate	std::accumulate(v.begin(),v.end(),0)	O(n)

Find/Search	manual loop	std::find, std::binary_search	O(n) / O(log n)

Insert at end	N/A	v.push_back(x)	amortized O(1)

Insert/delete in middle	manual shift	v.insert, v.erase	O(n)

5. Medium-Level Array Problems
Below are seven classic “medium” problems. For each, think about two approaches: a brute-force
𝑂
(
𝑛
2
)
O(n
2
 ) and an optimized (O(n)orO(n log n)` solution using STL utilities.

Problem 1: Two Sum
Description: Given vector<int> nums and an integer target, return indices of the two numbers such that they add up to target.

vector<int> twoSum(const vector<int>& nums, int target);
Hints:

Use a hash map (unordered_map) to record seen values → index.

On each nums[i], check if target - nums[i] exists.

Problem 2: Subarray with Given Sum (Positive Integers)
Description: Given a non-negative vector<int>, find a contiguous subarray whose sum equals a given S. Return its (start, end) indices or {-1,-1} if none.

pair<int,int> subarraySum(const vector<int>& nums, int S);
Hints:

Sliding window with two pointers, maintain running sum.

Expand end pointer; if sum > S, move start pointer.

Problem 3: Merge Two Sorted Arrays In-Place
Description: You have two sorted vector<int> A (size m with extra n slots at end) and vector<int> B (size n). Merge B into A sorted.

void mergeInto(vector<int>& A, int m, const vector<int>& B, int n);
Hints:

Work backwards from A[m+n-1].

Use three pointers: i=m-1, j=n-1, k=m+n-1.

Problem 4: Move Zeroes
Description: Given vector<int> nums, move all zeros to the end, preserving the order of non-zero elements.

void moveZeroes(vector<int>& nums);
Hints:

Two-pointer technique: lastNonZero = 0; swap whenever you see a non-zero.

Or use std::remove + fill.

Problem 5: Rotate Array
Description: Rotate vector<int> nums to the right by k steps, where k ≥ 0.

void rotate(vector<int>& nums, int k);
Hints:

Normalize k %= nums.size().

Reverse whole array, then reverse first k, then reverse remaining.

Problem 6: Maximum Product Subarray
Description: Find the contiguous subarray within an array (containing at least one number) which has the largest product.

int maxProduct(vector<int>& nums);
Hints:

Track both maxSoFar and minSoFar at each position (because negative flips sign).

Problem 7: Container With Most Water
Description: Given vector<int> height where each element represents a vertical line at that x-coordinate, find two lines which together with the x-axis form a container, such that the container contains the most water.

int maxArea(const vector<int>& height);
Hints:

Two-pointer: one at start, one at end, move the pointer at smaller height inward.

