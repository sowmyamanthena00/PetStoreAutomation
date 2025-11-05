package api.utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.DataProvider;

public class DataProviders {

    @DataProvider(name = "Data")
    public Object[][] getAllData() throws IOException {
        String path = System.getProperty("user.dir") + "\\testData\\TestData.xlsx";
        XLUtility xl = new XLUtility(path);

        int rownum = xl.getRowCount("Sheet1");
        int colcount = xl.getCellCount("Sheet1", 1);

        List<Object[]> validData = new ArrayList<>();

        for (int i = 1; i <= rownum; i++) {
            // Check if the first cell (UserID) is not empty
            String firstCell = xl.getCellData("Sheet1", i, 0);
            if (firstCell == null || firstCell.trim().isEmpty()) {
                continue; // skip empty rows
            }

            String[] rowData = new String[colcount];
            for (int j = 0; j < colcount; j++) {
                rowData[j] = xl.getCellData("Sheet1", i, j);
            }
            validData.add(rowData);
        }

        // Convert List<Object[]> to Object[][]
        Object[][] apidata = new Object[validData.size()][colcount];
        for (int i = 0; i < validData.size(); i++) {
            apidata[i] = validData.get(i);
        }

        return apidata;
    }

    @DataProvider(name = "UserNames")
    public Object[] getUserNames() throws IOException {
        String path = System.getProperty("user.dir") + "\\testData\\TestData.xlsx";
        XLUtility xl = new XLUtility(path);

        int rownum = xl.getRowCount("Sheet1");

        List<String> userNames = new ArrayList<>();

        for (int i = 1; i <= rownum; i++) {
            String username = xl.getCellData("Sheet1", i, 1);
            if (username == null || username.trim().isEmpty()) {
                continue; // skip blank usernames
            }
            userNames.add(username);
        }

        return userNames.toArray();
    }
}
