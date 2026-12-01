#Overview

This is a service offering APIs to manage (Create, Update, Fetch) WorkItems as well as checking and logging information about the request.


##How to run
From your terminal:
Check your java version, this project ran with java 27.
Build the project: `mvn clean package` 
From the terminal run: ` java -jar target/senior-interview-template-0.0.1-SNAPSHOT.jar` 
The application should start on localhost:8080

###Endpoints for testing:
#to create work items:
 - POST localhost:8080/api/work-items  
#to update status of work items:
 - PATCH localhost:8080/api/work-items/{id}
#to fetch a work item:
 - GET localhost:8080/api/work-items/{id}
#to fetch all work items:
 - GET localhost:8080/api/work-items

#to get information about API requests:
 - GET localhost:8080/api/request-logs


##Limitations and Future Improvements
Here are things I definitely would do or think about for a production-ready application:
 - implement rate-limiting, time outs, re-try mechanism and a circuit breaker.
 - Think about improving the request logging logic:
   - What should the application do if IP lookup fails? Reject or Allow?
   - Perhaps make the request logging asynchronous with a message queue to not slow down valid request times. 
   - Make sure GDPR is adhered to when saving IP addresses and we have mechanisms to delete. 
 - Implement Pagination with logic for GET endpoints
 - Write more tests, Cucumber integration tests and Contract Tests
 - Understand Concurrency requirements, what does the DB handle and do we need to implement anything additional

And probably many more :) - Looking forward to discussing them. 
