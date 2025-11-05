package api.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import api.endpoints.UserEndpoints;
import api.endpoints.UserEndpoints2;
import api.payloads.User;
import api.utilities.DataProviders;
import io.restassured.response.Response;

public class DDTests {
	
	
	@Test(priority=1, dataProvider="Data",dataProviderClass=DataProviders.class)
	public void testPostUser(String userID, String userName,String fname,String lname,String useremail,String pwd, String phone) {
		User userPayload=new User();
		int id = 0;
	    if (userID != null && !userID.trim().isEmpty()) {
	        id = Integer.parseInt(userID.trim());
	    }
		userPayload.setId(Integer.parseInt(userID));
		userPayload.setUsername(userName);
		userPayload.setFirstName(fname);
		userPayload.setLastName(lname);
		userPayload.setEmail(useremail);
		userPayload.setPassword(pwd);
		userPayload.setPhone(phone);
		
		Response res=UserEndpoints2.createUser(userPayload);
		res.then().log().body();

	    Assert.assertEquals(res.getStatusCode(), 200, "User creation failed for " + userName);
	}
	
	

	@Test(priority = 2, dataProvider = "UserNames", dataProviderClass = DataProviders.class)
	public void testDeleteUserByName(String userName) {
	    Response getRes = UserEndpoints2.readUser(userName);
	    if (getRes.getStatusCode() == 404) {
	        System.out.println("User not found: " + userName + ", skipping delete test");
	        return;
	    }
	
	    Response delRes = UserEndpoints2.deleteUser(userName);
	    delRes.then().log().body();
	
	    Assert.assertEquals(delRes.getStatusCode(), 200, "Delete failed for user " + userName);
	}
}
