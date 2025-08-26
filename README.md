# Introduction
**auth-server** acts as the authentication and authorization services. 
* Call the "/me" endpoint to authenticate the user
* Use a JWT (Json Web Token) wherein the token itself contains enough information for the resource server to do user authentication
        			
# Projects that need to be started before
* [config-server](/README.md) - For pulling the configuration information
* [webserver-registry](/README.md) - For starting the Eureka server since the authorization server also is a micro-service that needs to be registered with Eureka server.           	

# Running the application
* Build the application by running the `./gradlew clean build` gradle command at the **auth-server** project root folder on the terminal.
* If you want to run the application as jar file, then `java -jar build/libs/auth-server-3.0.1.jar`

* Testing OAuth2 - Authentication - Get Access Token & Refresh Token
`curl trusted-app:secret@localhost:8899/oauth/token -d "grant_type=password&username=user&password=password"`
* Testing OAuth2 - Call REST APIs
`curl -H "Authorization: Bearer [ACCESS_TOKEN]" localhost:8899/account/me`
* Testing OAuth2 - Refresh Token 
`curl -u trusted-app:secret http://localhost:8899/oauth/token -d grant_type=refresh_token -d refresh_token=<refresh_token>`

##Run with specific profiles:
java -jar -Dspring.profiles.active=[profile-name] build/libs/auth-server-3.0.1.jar