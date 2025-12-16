// ============== ENUMS ==============

enum PlotType {
    RES_5_MARLA(4000000, "5 Marla Residential"),
    RES_10_MARLA(7500000, "10 Marla Residential"),
    RES_1_KANAL(14000000, "1 Kanal Residential"),
    COMM_SHOP(3000000, "Commercial Shop"),
    COMM_OFFICE(5000000, "Commercial Office"),
    PARKING(200000, "Parking");

    private final int basePrice;
    private final String description;

    PlotType(int basePrice, String description) {
        this.basePrice = basePrice;
        this.description = description;
    }

    public int getBasePrice() { return basePrice; }
    public String getDescription() { return description; }
}

enum ShapeType {
    RECTANGLE, TRAPEZOID, L_SHAPE
}

// ============== PLOT CLASS ==============

class Plot {
    private String id;
    private PlotType type;
    private ShapeType shape;
    private double[] dimensions;
    private double area;
    private int price;
    private boolean available;

    public Plot(String id, PlotType type, ShapeType shape, double[] dimensions) {
        this.id = id;
        this.type = type;
        this.shape = shape;
        this.dimensions = dimensions;
        this.area = computeArea();
        this.price = type.getBasePrice();
        this.available = true;
    }

    private double computeArea() {
        switch (shape) {
            case RECTANGLE:
                return dimensions[0] * dimensions[1]; // width × depth
            case TRAPEZOID:
                return ((dimensions[0] + dimensions[1]) / 2.0) * dimensions[2]; // ((front + back) / 2) × depth
            case L_SHAPE:
                return (dimensions[0] * dimensions[1]) + (dimensions[2] * dimensions[3]); // (w1 × d1) + (w2 × d2)
            default:
                return 0;
        }
    }

    public boolean book() {
        if (available) {
            available = false;
            return true;
        }
        return false;
    }

    public boolean cancel() {
        if (!available) {
            available = true;
            return true;
        }
        return false;
    }

    public String getId() { return id; }
    public PlotType getType() { return type; }
    public ShapeType getShape() { return shape; }
    public double getArea() { return area; }
    public int getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public String getSummary() {
        return String.format("%s | %s | %.0f sq.units | PKR %,d | %s",
                id, type.name(), area, price, available ? "AVAILABLE" : "BOOKED");
    }

    public String getShortStatus() {
        return available ? "A" : "X";
    }
}

// ============== CORNER PLOT CLASS ==============

class CornerPlot extends Plot {
    private static final double CORNER_PREMIUM = 0.08; // 8%
    private double secondFrontage;

    public CornerPlot(String id, PlotType type, ShapeType shape, double[] dimensions, double secondFrontage) {
        super(id, type, shape, dimensions);
        this.secondFrontage = secondFrontage;
        applyCornerPremium();
    }

    private void applyCornerPremium() {
        int basePrice = getType().getBasePrice();
        int premiumPrice = (int) (basePrice * (1 + CORNER_PREMIUM));
        // Using reflection-like approach through calculation
    }

    @Override
    public int getPrice() {
        return (int) (getType().getBasePrice() * (1 + CORNER_PREMIUM));
    }

    @Override
    public String getSummary() {
        return String.format("%s | %s CORNER | %.0f sq.units | PKR %,d | %s",
                getId(), getType().name(), getArea(), getPrice(), isAvailable() ? "AVAILABLE" : "BOOKED");
    }

    public double getSecondFrontage() { return secondFrontage; }
}

// ============== PARK CLASS ==============

class Park {
    private String name;
    private ShapeType shape;
    private double[] dimensions;
    private double area;

    public Park(String name, ShapeType shape, double[] dimensions) {
        this.name = name;
        this.shape = shape;
        this.dimensions = dimensions;
        this.area = computeArea();
    }

    private double computeArea() {
        if (shape == ShapeType.RECTANGLE && dimensions.length >= 2) {
            return dimensions[0] * dimensions[1];
        }
        return 0;
    }

    public String getName() { return name; }
    public double getArea() { return area; }

    public String getSummary() {
        return String.format("%s (%s, %.0f sq.units)", name, shape.name(), area);
    }
}

// ============== SHOP CLASS ==============

class Shop {
    private String id;
    private int price;
    private boolean available;

    public Shop(String id) {
        this.id = id;
        this.price = PlotType.COMM_SHOP.getBasePrice();
        this.available = true;
    }

    public boolean book() {
        if (available) {
            available = false;
            return true;
        }
        return false;
    }

    public boolean cancel() {
        if (!available) {
            available = true;
            return true;
        }
        return false;
    }

    public String getId() { return id; }
    public int getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public String getSummary() {
        return String.format("Shop %s | PKR %,d | %s", id, price, available ? "VACANT" : "OCCUPIED");
    }
}

// ============== COMMERCIAL MARKET CLASS ==============

class CommercialMarket {
    private Shop[] shops;
    private int shopCount;

    public CommercialMarket(int numberOfShops) {
        shops = new Shop[numberOfShops];
        shopCount = numberOfShops;
        for (int i = 0; i < numberOfShops; i++) {
            shops[i] = new Shop("S-" + String.format("%03d", i + 1));
        }
    }

    public Shop[] getVacantShops() {
        // Two-pass filtering
        int count = 0;
        for (int i = 0; i < shopCount; i++) {
            if (shops[i].isAvailable()) count++;
        }

        Shop[] vacant = new Shop[count];
        int idx = 0;
        for (int i = 0; i < shopCount; i++) {
            if (shops[i].isAvailable()) {
                vacant[idx++] = shops[i];
            }
        }
        return vacant;
    }

    public int getTotalShops() { return shopCount; }
    public Shop[] getShops() { return shops; }

    public String getSummary() {
        int vacant = getVacantShops().length;
        return String.format("Commercial Market | %d shops (%d vacant, %d occupied)",
                shopCount, vacant, shopCount - vacant);
    }
}

// ============== BLOCK CLASS ==============

class Block {
    private String name;
    private Plot[][] plots; // Jagged 2D array
    private int[] streetLengths;
    private Park[] parks;
    private int parkCount;
    private CommercialMarket market;

    public Block(String name) {
        this.name = name;
        this.streetLengths = new int[]{10, 11, 12, 13, 14}; // Default jagged lengths
        this.parks = new Park[2];
        this.parkCount = 0;
        initializePlots();
        initializeAmenities();
    }

    public Block(String name, int[] customStreetLengths) {
        this.name = name;
        this.streetLengths = customStreetLengths;
        this.parks = new Park[2];
        this.parkCount = 0;
        initializePlots();
        initializeAmenities();
    }

    private void initializePlots() {
        plots = new Plot[streetLengths.length][];
        
        for (int street = 0; street < streetLengths.length; street++) {
            plots[street] = new Plot[streetLengths[street]];
            PlotType streetType = getPlotTypeForStreet(street);
            ShapeType streetShape = getShapeForStreet(street);
            
            for (int plot = 0; plot < streetLengths[street]; plot++) {
                String id = String.format("%d-%03d", street + 1, plot + 1);
                
                // Check if parking (every 5th plot)
                if ((plot + 1) % 5 == 0) {
                    plots[street][plot] = new Plot(id, PlotType.PARKING, ShapeType.RECTANGLE, 
                            new double[]{10, 20});
                }
                // Check if corner plot (every 4th on residential streets)
                else if (street < 3 && (plot + 1) % 4 == 0) {
                    double[] dims = getDimensionsForType(streetType, streetShape);
                    plots[street][plot] = new CornerPlot(id, streetType, streetShape, dims, 15.0);
                }
                // Regular plot
                else {
                    double[] dims = getDimensionsForType(streetType, streetShape);
                    plots[street][plot] = new Plot(id, streetType, streetShape, dims);
                }
            }
        }
    }

    private PlotType getPlotTypeForStreet(int street) {
        switch (street) {
            case 0: return PlotType.RES_5_MARLA;
            case 1: return PlotType.RES_10_MARLA;
            case 2: return PlotType.RES_1_KANAL;
            case 3: return PlotType.COMM_SHOP;
            case 4: return PlotType.COMM_OFFICE;
            default: return PlotType.RES_5_MARLA;
        }
    }

    private ShapeType getShapeForStreet(int street) {
        switch (street) {
            case 0:
            case 1: return ShapeType.RECTANGLE;
            case 2: return ShapeType.TRAPEZOID;
            case 3:
            case 4: return ShapeType.RECTANGLE;
            default: return ShapeType.RECTANGLE;
        }
    }

    private double[] getDimensionsForType(PlotType type, ShapeType shape) {
        if (shape == ShapeType.RECTANGLE) {
            switch (type) {
                case RES_5_MARLA: return new double[]{25, 50};  // 1250 sq units
                case RES_10_MARLA: return new double[]{35, 70}; // 2450 sq units
                case RES_1_KANAL: return new double[]{50, 100}; // 5000 sq units
                case COMM_SHOP: return new double[]{20, 30};    // 600 sq units
                case COMM_OFFICE: return new double[]{30, 40};  // 1200 sq units
                default: return new double[]{10, 20};           // 200 sq units
            }
        } else if (shape == ShapeType.TRAPEZOID) {
            return new double[]{45, 55, 100}; // front=45, back=55, depth=100 → 5000 sq units
        }
        return new double[]{20, 30};
    }

    private void initializeAmenities() {
        // Add parks
        addPark(new Park("Central Park", ShapeType.RECTANGLE, new double[]{100, 150}));
        addPark(new Park("Children's Park", ShapeType.RECTANGLE, new double[]{50, 75}));
        
        // Add market with 15 shops
        market = new CommercialMarket(15);
    }

    public void addPark(Park park) {
        if (parkCount < parks.length) {
            parks[parkCount++] = park;
        }
    }

    public Plot findPlot(String plotId) {
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].getId().equals(plotId)) {
                    return plots[i][j];
                }
            }
        }
        return null;
    }

    public boolean bookPlot(String plotId) {
        Plot plot = findPlot(plotId);
        if (plot != null) {
            return plot.book();
        }
        return false;
    }

    public boolean cancelPlot(String plotId) {
        Plot plot = findPlot(plotId);
        if (plot != null) {
            return plot.cancel();
        }
        return false;
    }

    public int getTotalPlots() {
        int total = 0;
        for (int i = 0; i < plots.length; i++) {
            total += plots[i].length;
        }
        return total;
    }

    public int getAvailablePlots() {
        int count = 0;
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].isAvailable()) count++;
            }
        }
        return count;
    }

    public Plot[] getPlotsByType(PlotType type) {
        // Two-pass filtering
        int count = 0;
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].getType() == type) count++;
            }
        }

        Plot[] result = new Plot[count];
        int idx = 0;
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].getType() == type) {
                    result[idx++] = plots[i][j];
                }
            }
        }
        return result;
    }

    public String getName() { return name; }
    public Plot[][] getPlots() { return plots; }
    public Park[] getParks() { return parks; }
    public int getParkCount() { return parkCount; }
    public CommercialMarket getMarket() { return market; }

    public void printLayout() {
        System.out.println("\n=== Block " + name + " Layout ===");
        System.out.println("Total Plots: " + getTotalPlots() + " | Available: " + getAvailablePlots());
        
        for (int i = 0; i < plots.length; i++) {
            System.out.print("Street " + (i + 1) + ": ");
            for (int j = 0; j < plots[i].length; j++) {
                System.out.print(plots[i][j].getId() + "(" + plots[i][j].getShortStatus() + ") ");
            }
            System.out.println();
        }
    }

    public void printDetails() {
        System.out.println("\n=== Block " + name + " Details ===");
        System.out.println("Total Plots: " + getTotalPlots() + " | Available: " + getAvailablePlots());
        
        System.out.println("\n--- Plots ---");
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                System.out.println(plots[i][j].getSummary());
            }
        }

        System.out.println("\n--- Amenities ---");
        System.out.println("Parks:");
        for (int i = 0; i < parkCount; i++) {
            System.out.println("  " + parks[i].getSummary());
        }
        
        System.out.println("\n" + market.getSummary());
    }
}

// ============== HOUSING SOCIETY CLASS ==============

class HousingSociety {
    private String name;
    private Block[] blocks;
    private int blockCount;

    public HousingSociety(String name) {
        this.name = name;
        this.blocks = new Block[3];
        this.blockCount = 0;
        initializeDefaultBlocks();
    }

    private void initializeDefaultBlocks() {
        addBlock(new Block("A"));
        addBlock(new Block("B"));
        addBlock(new Block("C"));
    }

    public void addBlock(Block block) {
        if (blockCount >= blocks.length) {
            growBlockArray();
        }
        blocks[blockCount++] = block;
    }

    private void growBlockArray() {
        Block[] newBlocks = new Block[blocks.length * 2];
        for (int i = 0; i < blockCount; i++) {
            newBlocks[i] = blocks[i];
        }
        blocks = newBlocks;
    }

    public Block findBlock(String blockName) {
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i].getName().equalsIgnoreCase(blockName)) {
                return blocks[i];
            }
        }
        return null;
    }

    public boolean bookPlot(String blockName, String plotId) {
        Block block = findBlock(blockName);
        if (block != null) {
            return block.bookPlot(plotId);
        }
        return false;
    }

    public boolean cancelPlot(String blockName, String plotId) {
        Block block = findBlock(blockName);
        if (block != null) {
            return block.cancelPlot(plotId);
        }
        return false;
    }

    public int getTotalPlots() {
        int total = 0;
        for (int i = 0; i < blockCount; i++) {
            total += blocks[i].getTotalPlots();
        }
        return total;
    }

    public int getAvailablePlots() {
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            count += blocks[i].getAvailablePlots();
        }
        return count;
    }

    public String getName() { return name; }
    public Block[] getBlocks() { return blocks; }
    public int getBlockCount() { return blockCount; }

    public void printSummary() {
        System.out.println("\n============================================");
        System.out.println("HOUSING SOCIETY: " + name);
        System.out.println("============================================");
        System.out.println("Total Blocks: " + blockCount);
        System.out.println("Total Plots: " + getTotalPlots());
        System.out.println("Available Plots: " + getAvailablePlots());
        
        for (int i = 0; i < blockCount; i++) {
            blocks[i].printLayout();
        }
    }
}

// ============== CITY HOUSING CLASS ==============

class CityHousing {
    private String cityName;
    private HousingSociety[] societies;
    private int societyCount;

    public CityHousing(String cityName) {
        this.cityName = cityName;
        this.societies = new HousingSociety[2];
        this.societyCount = 0;
    }

    public void addSociety(HousingSociety society) {
        if (societyCount >= societies.length) {
            growSocietyArray();
        }
        societies[societyCount++] = society;
    }

    private void growSocietyArray() {
        HousingSociety[] newSocieties = new HousingSociety[societies.length * 2];
        for (int i = 0; i < societyCount; i++) {
            newSocieties[i] = societies[i];
        }
        societies = newSocieties;
    }

    public HousingSociety findSociety(String societyName) {
        for (int i = 0; i < societyCount; i++) {
            if (societies[i].getName().equalsIgnoreCase(societyName)) {
                return societies[i];
            }
        }
        return null;
    }

    public boolean bookPlot(String societyName, String blockName, String plotId) {
        HousingSociety society = findSociety(societyName);
        if (society != null) {
            return society.bookPlot(blockName, plotId);
        }
        return false;
    }

    public boolean cancelPlot(String societyName, String blockName, String plotId) {
        HousingSociety society = findSociety(societyName);
        if (society != null) {
            return society.cancelPlot(blockName, plotId);
        }
        return false;
    }

    public String findFirstAvailableCornerKanal() {
        for (int i = 0; i < societyCount; i++) {
            HousingSociety society = societies[i];
            for (int j = 0; j < society.getBlockCount(); j++) {
                Block block = society.getBlocks()[j];
                Plot[][] plots = block.getPlots();
                
                for (int s = 0; s < plots.length; s++) {
                    for (int p = 0; p < plots[s].length; p++) {
                        Plot plot = plots[s][p];
                        if (plot instanceof CornerPlot && 
                            plot.getType() == PlotType.RES_1_KANAL && 
                            plot.isAvailable()) {
                            return String.format("%s > Block %s > Plot %s (%s CORNER, area %.0f sq.units, PKR %,d)",
                                    society.getName(), block.getName(), plot.getId(),
                                    plot.getType().name(), plot.getArea(), plot.getPrice());
                        }
                    }
                }
            }
        }
        return "No available 1 Kanal corner plots found";
    }

    public void printCitySummary() {
        System.out.println("\n================================================");
        System.out.println("CITY: " + cityName);
        System.out.println("================================================");
        System.out.println("Total Societies: " + societyCount);
        
        for (int i = 0; i < societyCount; i++) {
            societies[i].printSummary();
        }
    }

    public String getCityName() { return cityName; }
}

// ============== DEMO CLASSES ==============

class PlotDemo {
    public static void main(String[] args) {
        System.out.println("=== PLOT DEMO ===\n");
        
        // Regular plot
        Plot plot1 = new Plot("1-001", PlotType.RES_5_MARLA, ShapeType.RECTANGLE, 
                new double[]{25, 50});
        System.out.println("Regular Plot:");
        System.out.println(plot1.getSummary());
        
        // Corner plot
        CornerPlot plot2 = new CornerPlot("3-004", PlotType.RES_1_KANAL, ShapeType.TRAPEZOID,
                new double[]{45, 55, 100}, 15.0);
        System.out.println("\nCorner Plot:");
        System.out.println(plot2.getSummary());
        
        // Booking
        System.out.println("\nBooking plot 1-001: " + (plot1.book() ? "SUCCESS" : "FAILED"));
        System.out.println(plot1.getSummary());
        
        // Try booking again
        System.out.println("\nTrying to book again: " + (plot1.book() ? "SUCCESS" : "FAILED"));
        
        // Cancel
        System.out.println("\nCancelling booking: " + (plot1.cancel() ? "SUCCESS" : "FAILED"));
        System.out.println(plot1.getSummary());
    }
}

class SocietyDemo {
    public static void main(String[] args) {
        System.out.println("=== HOUSING SOCIETY MANAGEMENT SYSTEM ===\n");
        
        // Create Lahore city
        CityHousing lahore = new CityHousing("Lahore");
        
        // Create societies
        HousingSociety lda1 = new HousingSociety("LDA Avenue 1");
        HousingSociety lda2 = new HousingSociety("LDA Avenue 2");
        
        lahore.addSociety(lda1);
        lahore.addSociety(lda2);
        
        // Print city summary
        lahore.printCitySummary();
        
        // Workflow demonstrations
        System.out.println("\n\n=== WORKFLOW DEMONSTRATIONS ===\n");
        
        // 1. Book a plot
        System.out.println("1. Booking plot 3-007 in LDA Avenue 1, Block A:");
        boolean booked = lahore.bookPlot("LDA Avenue 1", "A", "3-007");
        System.out.println("Result: " + (booked ? "SUCCESS" : "FAILED"));
        
        // Show updated layout
        Block blockA = lda1.findBlock("A");
        if (blockA != null) {
            blockA.printLayout();
        }
        
        // 2. Try to book same plot again
        System.out.println("\n2. Attempting to book 3-007 again:");
        booked = lahore.bookPlot("LDA Avenue 1", "A", "3-007");
        System.out.println("Result: " + (booked ? "SUCCESS" : "FAILED (already booked)"));
        
        // 3. Cancel booking
        System.out.println("\n3. Cancelling booking for plot 3-007:");
        boolean cancelled = lahore.cancelPlot("LDA Avenue 1", "A", "3-007");
        System.out.println("Result: " + (cancelled ? "SUCCESS" : "FAILED"));
        
        if (blockA != null) {
            blockA.printLayout();
        }
        
        // 4. Search for corner plot
        System.out.println("\n4. Finding first available 1 Kanal corner plot in LDA Avenue 2:");
        String cornerPlot = lahore.findFirstAvailableCornerKanal();
        System.out.println(cornerPlot);
        
        // 5. Show vacant shops in Block C market
        System.out.println("\n5. First 3 vacant shops in LDA Avenue 1, Block C market:");
        Block blockC = lda1.findBlock("C");
        if (blockC != null) {
            Shop[] vacantShops = blockC.getMarket().getVacantShops();
            int count = Math.min(3, vacantShops.length);
            for (int i = 0; i < count; i++) {
                System.out.println("  " + vacantShops[i].getSummary());
            }
        }
        
        System.out.println("\n=== END OF DEMO ===");
    }
}