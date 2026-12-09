# Quiz Leaderboard (Java)

Java program that polls a quiz API, de-duplicates scores and prints a ranked leaderboard.

## What it does
- Polls the API 10 times (5 s apart) using `HttpURLConnection`
- Retries failed requests (e.g. 503) up to 3 times
- Parses the JSON response manually, without external libraries
- Ignores duplicate entries using a `roundId + participant` key
- Sums scores per participant and sorts them in descending order

## Concepts used
HashMap, HashSet, List sorting with a comparator, string parsing, HTTP, exception handling

## Run
javac QuizLeaderboard.java
java QuizLeaderboard

## Sample output
Charlie -> 260
Bob -> 200
Alice -> 195
Total Score: 655
