public class MenuItem {
    private String id;
    private Category category;
    private double price;
    private String description;

    public MenuItem(String id, String name, String category, double price, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
    }

    public String getid() { 
        return id; 
    }

    public void setID() {
        this.id = id;
        validateID();
    }
    
    public String getName() {
        return name; 
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        reutrn description;
    }

    public void setDescription(String Description) {
        this.description = description;
    }

    //method to validate ID
    public void validateID() {
        if (id == null || !id.matches("^[A-Z]{4}\\d{3}$")) {
            throw new IllegalArgumentException("Invalid ID format.")
        }

    }        
}