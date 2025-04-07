# Watt a Brew! - Coffee Shop Simulation

Group 9 - Augustin Renard, Gilbert Scott, Anastasiia Sydorchuk, Jemima Thomas

## Introduction
Watt a Brew! is a coffee shop simulation project developed for the Advanced Software Engineering coursework. This Java-based application demonstrates planned iterative development by combining a GUI for order placement with backend order processing, discount management, and multithreading.

## Key Classes Overview
- **MenuItem:** Represents each menu item with details like ID, name, category, price, and description. Ensures data validity through constructor checks.
- **Menu:** Manages and stores `MenuItem` objects in a HashMap for efficient lookup.
- **Order:** Captures customer orders including timestamp, customer ID, and a list of ordered items.
- **OrderManager:** Handles order placement, processing, and report generation.
- **Discount:** Applies discount rules (e.g., 20% off under specific conditions) to orders.
- **ReportGenerator:** Generates summary reports covering menu orders and total revenue.
- **CoffeeShopApp:** The main class that initializes the system and integrates all components.

## Weekly Schedule (Weeks 6–12)
**Week 6:** 
- Complete Core Classes Implementation ✅
- Implement File Handling ✅
- Develop Simple GUI for order placement ✅

**Week 7:**  
- Implement Exception Handling ✅
- Develop Discount class and integration ✅
- Generate Sales report (on exit) ✅

**Week 8:**  
- Unit Testing using Junit ✅
- GUI Enhancement ✅
- Peer review and code refinement ✅
- Finalize and submit Stage 1 Group Report ✅

**Week 9:**  
- Refactor code for multithreading ✅
- Implement Initial Threads ✅
- Plan Synchronization and Design Patterns


**Week 10:**  
- Enhance GUI with real-time updates ✅
- Implement Queue-based order handling ✅
- Thread Syncrhonization
- Logging ✅

**Week 11:**  
- Perform comprehensive testing  
- Optimize multithreaded operations
- Implement Runtime Controls

**Week 12:**  
- Finalize documentation  
- Package application as a runnable jar  
- Submit final project and report