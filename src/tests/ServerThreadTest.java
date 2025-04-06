//package tests;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.util.List;
//
//import javax.swing.DefaultListModel;
//
//import main.model.ServerThread;
//import org.junit.jupiter.api.Test;
//
//import main.helpers.Log;
//import main.interfaces.Observer;
//import main.model.Menu;
//import main.model.MenuItem;
//import main.model.OrderManager;
//import main.views.CoffeeShopGUI;
//
//class ServerThreadTest {
//
//
//	@Test
//	void addAndRemoveObservers () {
//
////		ServerThread testThread = new ServerThread(1, null, null);
////
//		DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
//
//		CoffeeShopGUI testGui = new CoffeeShopGUI(menuListModel, null);
//
//		testThread.registerObserver(testGui);
//
//		List<Observer> observers = testThread.getObserver();
//
//		assertTrue(observers.contains(testGui));
//
//		testThread.removeObserver(testGui);
//
//		assertFalse(observers.contains(testGui));
//
//	}
//
//
//}
