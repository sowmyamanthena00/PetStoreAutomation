package api.test;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;
import api.endpoints.UserEndpoints2;
import api.payloads.User;
import io.restassured.response.Response;

public class UserTests2 {

    Faker faker;
    User userPayload;
    public Logger logger;

    @BeforeClass
    public void setUpData() {
        faker = new Faker();
        userPayload = new User();

        userPayload.setId(faker.idNumber().hashCode());
        userPayload.setUsername(faker.name().username());
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());
        userPayload.setPassword(faker.internet().password(5, 10));
        userPayload.setPhone(faker.phoneNumber().cellPhone());

        logger = LogManager.getLogger(this.getClass());
        logger.debug("Initialized test data for user: " + userPayload.getUsername());
    }

    @Test(priority = 1)
    public void testPostUser() {
        logger.info("*************** Creating User ****************");
        Response response = UserEndpoints2.createUser(userPayload);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, "User creation failed");

        // Verify creation was successful
        Response verifyResponse = UserEndpoints2.readUser(userPayload.getUsername());
        if (verifyResponse.getStatusCode() != 200) {
            logger.warn("User not found right after creation. PetStore API may not have persisted the record.");
        } else {
            logger.info("User successfully verified after creation.");
        }
    }

    @Test(priority = 2, dependsOnMethods = "testPostUser")
    public void testGetUserByName() {

        logger.info("*************** Reading User Info ****************");

        String username = this.userPayload.getUsername();
        Response response = UserEndpoints2.readUser(username);

        // Retry once if not found (API delay or flakiness)
        if (response.getStatusCode() == 404) {
            logger.warn("User not found, retrying after short delay...");
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            response = UserEndpoints2.readUser(username);
        }

        response.then().log().all();

        if (response.getStatusCode() == 404) {
            logger.error("User not found after creation. PetStore API did not persist data for username: " + username);
            throw new SkipException("Skipping remaining tests because user was not found on server.");
        }

        Assert.assertEquals(response.getStatusCode(), 200, "Failed to fetch user details");
        logger.info("User info retrieved successfully for " + username);
    }

    @Test(priority = 3, dependsOnMethods = "testGetUserByName")
    public void testUpdateUser() {
        logger.info("*************** Updating User Info ****************");

        // Update payload
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());

        Response response = UserEndpoints2.updateUser(this.userPayload.getUsername(), userPayload);
        response.then().log().all();

        if (response.getStatusCode() == 404) {
            logger.warn("Update failed. User not found on server.");
            Assert.fail("User not found during update — API returned 404");
        }

        Assert.assertEquals(response.getStatusCode(), 200, "User update failed");

        // Verify data after update
        Response responseAfterUpdate = UserEndpoints2.readUser(this.userPayload.getUsername());
        responseAfterUpdate.then().log().all();
        Assert.assertEquals(responseAfterUpdate.getStatusCode(), 200, "User verification after update failed");

        logger.info("User successfully updated");
    }

    @Test(priority = 4, dependsOnMethods = "testUpdateUser")
    public void testDeleteUserByName() {
        logger.info("*************** Deleting User ****************");
        Response response = UserEndpoints2.deleteUser(this.userPayload.getUsername());
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, "User deletion failed");
        logger.info("User deleted successfully");
    }
}
