//package tests;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import javax.swing.DefaultListModel;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import main.model.Menu;
//import main.model.MenuItem;
//import main.model.Order;
//import main.model.OrderBatch;
//
//class OrderBatchTest {
//
//	@Test
//	void getMethodTests() {
//
//		String custID = "cust1000";
//
//		List<Order> testOrders = new ArrayList<Order>();
//
//		MenuItem testMenuItem = new MenuItem("A100", null, null, 9.99, null);
//
//		Order testOrder1 = new Order("ord1000", custID, testMenuItem, null);
//		Order testOrder2 = new Order("ord1001", custID, testMenuItem, null);
//
//		testOrders.add(testOrder1);
//		testOrders.add(testOrder2);
//
//		OrderBatch testBatch = new OrderBatch(custID, testOrders);
//
//		assertEquals(testBatch.getCustomerID(), "cust1000");
//
//
//		List<Order> getOrders = testBatch.getOrders();
//
//
//		assertEquals(testOrders, getOrders);
//
//	}
//
//	@Test
//	void getOrderDetailsTest() {
//
//		String custID = "cust1000";
//		String itemName1 = "itemName1";
//		String itemName2 = "itemName2";
//
//		List<Order> testOrders = new ArrayList<Order>();
//
//		MenuItem testMenuItem1 = new MenuItem("A100", itemName1, null, 9.99, null);
//		MenuItem testMenuItem2 = new MenuItem("A101", itemName2, null, 9.99, null);
//		Order testOrder1 = new Order("ord1000", custID, testMenuItem1, null);
//		Order testOrder2 = new Order("ord1000", custID, testMenuItem2, null);
//
//		testOrders.add(testOrder1);
//		OrderBatch testBatch1 = new OrderBatch(custID, testOrders);
//
//		// singular item
//		assertEquals(testBatch1.getOrderDetails(),"Customer " + custID + ": " + itemName1);
//
//
//		testOrders.add(testOrder2);
//		OrderBatch testBatch2 = new OrderBatch(custID, testOrders);
//
//		// two items
//		assertEquals(testBatch2.getOrderDetails(),"Customer " + custID + ": " + itemName1 +", "+ itemName2);
//
//	}
//
//	@Test
//	void toStringTest() {
//
//		String custID = "cust1000";
//		String itemName1 = "itemName1";
//		String itemName2 = "itemName2";
//
//		List<Order> testOrders = new ArrayList<Order>();
//
//		MenuItem testMenuItem1 = new MenuItem("A100", itemName1, null, 9.99, null);
//		MenuItem testMenuItem2 = new MenuItem("A101", itemName2, null, 9.99, null);
//		Order testOrder1 = new Order("ord1000", custID, testMenuItem1, null);
//		Order testOrder2 = new Order("ord1000", custID, testMenuItem2, null);
//
//		testOrders.add(testOrder1);
//		OrderBatch testBatch1 = new OrderBatch(custID, testOrders);
//
//
//		// singular item
//		assertEquals(testBatch1.toString(),"OrderBatch{Customer=" + custID + ", Orders=Customer " + custID + ": "+ itemName1 +"}");
//
//
//		testOrders.add(testOrder2);
//		OrderBatch testBatch2 = new OrderBatch(custID, testOrders);
//
//		// two items
//		assertEquals(testBatch2.toString(),"OrderBatch{Customer=" + custID + ", Orders=Customer " +
//											custID + ": "+ itemName1 + ", " + itemName2 + "}");
//
//	}
//
//}
