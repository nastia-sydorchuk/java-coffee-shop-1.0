package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import main.helpers.Log;

class LogTest {
	
	Log threadFirstInstance;
	Log threadSecondInstance;
	Log threadThirdInstance;

	@Test
	void getInstanceTest() {
		
		Log firstInstance = Log.getInstance();
		
		Log secondInstance = Log.getInstance();
		
		Log thirdInstance = Log.getInstance();
		
		// instance objects are equal is they are the same object
		// fails if get instance creates different objects
		assertEquals(firstInstance, secondInstance);
		assertEquals(secondInstance, thirdInstance);
		
	}
	
	@Test
	void getInstanceThreadSfatelyTest() {
		
		// test thread safety by running Log.getInstance() in separate threads
		new Thread(() -> { threadFirstInstance = Log.getInstance(); }).start();
		new Thread(() -> { threadSecondInstance = Log.getInstance(); }).start();
		new Thread(() -> { threadThirdInstance = Log.getInstance(); }).start();
		
		assertEquals(threadFirstInstance, threadSecondInstance);
		assertEquals(threadSecondInstance, threadThirdInstance);
		
	}

}
