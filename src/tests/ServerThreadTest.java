
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import javax.swing.DefaultListModel;

import main.model.ServerThread;
import org.junit.jupiter.api.Test;

import main.OrderModel;
import main.helpers.Log;
import main.interfaces.Observer;
import main.model.Menu;
import main.model.MenuItem;
import main.model.OrderManager;
import main.views.CoffeeShopGUI;

class ServerThreadTest {


	@Test
	void addAndRemoveObservers () {

		ServerThread testThread1 = new ServerThread(1, null, null);
		ServerThread testThread2 = new ServerThread(2, null, null);
		
		DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
		
		OrderModel orderModel = new OrderModel();

		CoffeeShopGUI testGui = new CoffeeShopGUI(menuListModel, null, testThread1, testThread2, null, orderModel);
		
		List<Observer> observers = testThread1.getObserver();

		// assert that observer was added by CoffeeShopGUI constructor
		assertTrue(observers.contains(testGui));
		

		testThread1.removeObserver(testGui);
		// assert that observer was removed
		assertFalse(observers.contains(testGui));
		
		testThread1.registerObserver(testGui);
		// assert that the same observer was re-added
		assertTrue(observers.contains(testGui));

	}


}
