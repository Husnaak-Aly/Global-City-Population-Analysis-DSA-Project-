import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

class City {
    String cityName;
    String region;
    int population2024;
    int population2023;
    City next;

    public City(String cityName, String region, int population2024, int population2023) {
        this.cityName = cityName;
        this.region = region;
        this.population2024 = population2024;
        this.population2023 = population2023;
    }

    public double calculateGrowthRate() {
        return (population2024 - population2023) / (double) population2023 * 100;
    }

    @Override
    public String toString() {
        return cityName + " (2023: " + population2023 + ", 2024: " + population2024 + ")";
    }
}

class CityList {
    City head;

    void addLocation(City newLocation) {
        if (head == null || head.population2024 < newLocation.population2024) {
            newLocation.next = head;
            head = newLocation;
            return;
        }
        City current = head;
        while (current.next != null && current.next.population2024 >= newLocation.population2024) {
            current = current.next;
        }
        newLocation.next = current.next;
        current.next = newLocation;
    }

    int totalPopulation(int year) {
        int total = 0;
        City current = head;
        while (current != null) {
            total += (year == 2024) ? current.population2024 : current.population2023;
            current = current.next;
        }
        return total;
    }

    public City findMedian() {
        if (head == null) return null;

        City slow = head;
        City fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }
}
class ContinentPopulation {
    String continentName;
    int totalPopulation2024;
    int totalPopulation2023;
    ContinentPopulation next;
    public ContinentPopulation(String continentName, int totalPopulation2024, int totalPopulation2023) {
        this.continentName = continentName;
        this.totalPopulation2024 = totalPopulation2024;
        this.totalPopulation2023 = totalPopulation2023;
    }
}
class ContinentPopulationStack {
    private ContinentPopulation top;
    public void push(ContinentPopulation continentPopulation) {
        if (top == null || continentPopulation.totalPopulation2024 > top.totalPopulation2024) {
            continentPopulation.next = top;
            top = continentPopulation;
        } else {
            ContinentPopulation current = top;
            while (current.next != null && current.next.totalPopulation2024 > continentPopulation.totalPopulation2024) {
                current = current.next;
            }
            continentPopulation.next = current.next;
            current.next = continentPopulation;
        }
    }
    public void display() {
        ContinentPopulation current = top;
        while (current != null) {
            System.out.println(current.continentName + " (2024: " + current.totalPopulation2024 + ", 2023: " + current.totalPopulation2023 + ")");
            current = current.next;
        }
    }
}
public class PopulationAnalysis {
    CityList asia = new CityList();
    CityList europe = new CityList();
    CityList africa = new CityList();
    CityList northAmerica = new CityList();
    CityList southAmerica = new CityList();
    CityList oceania = new CityList();
    public void loadData(String filePath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // Skip the header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                String name = data[0];
                String region = data[2];
                int pop2024;
                int pop2023;

                try {
                    pop2024 = Integer.parseInt(data[3]);
                    pop2023 = Integer.parseInt(data[4]);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid population data for city: " + name);
                    continue; // Skip this city
                }
                City location = new City(name, region, pop2024, pop2023);
                switch (region.toLowerCase()) {
                    case "asia" -> asia.addLocation(location);
                    case "europe" -> europe.addLocation(location);
                    case "africa" -> africa.addLocation(location);
                    case "north america" -> northAmerica.addLocation(location);
                    case "south america" -> southAmerica.addLocation(location);
                    case "oceania" -> oceania.addLocation(location);
                    default -> System.out.println("Unknown region: " + region);
                }
            }
        }
    }
    public void calculateContinentPopulations() {
        ContinentPopulationStack populationStack = new ContinentPopulationStack();

        // Array of CityList and their names for easier iteration
        CityList[] continents = {asia, europe, africa, northAmerica, southAmerica, oceania};
        String[] continentNames = {"Asia", "Europe", "Africa", "North America", "South America", "Oceania"};

        for (int i = 0; i < continents.length; i++) {
            CityList continent = continents[i];
            int total2024 = continent.totalPopulation(2024);
            int total2023 = continent.totalPopulation(2023);
            ContinentPopulation continentPopulation = new ContinentPopulation(continentNames[i], total2024, total2023);
            populationStack.push(continentPopulation);
        }

        System.out.println("Continents sorted by total population in 2024 (highest at top):");
        populationStack.display();
    }

    public void displayShrinkingCities() {
        displayCitiesWithDecliningPopulation(asia, "Asia");
        displayCitiesWithDecliningPopulation(europe, "Europe");
        displayCitiesWithDecliningPopulation(africa, "Africa");
        displayCitiesWithDecliningPopulation(northAmerica, "North America");
        displayCitiesWithDecliningPopulation(southAmerica, "South America");
        displayCitiesWithDecliningPopulation(oceania, "Oceania");
    }
    private void displayCitiesWithDecliningPopulation(CityList continent, String continentName) {
        City current = continent.head;
        System.out.println("Declining cities in " + continentName + ":");
        boolean found = false;
        while (current != null) {
            if (current.population2024 < current.population2023) {
                System.out.println(current);
                found = true;
            }
            current = current.next;
        }
        if (!found) {
            System.out.println("No declining cities found.");
        }
    }

    public void findRegionWithLowestPopulation() {
        CityList[] regions = {asia, europe, africa, northAmerica, southAmerica, oceania};
        String[] regionNames = {"Asia", "Europe", "Africa", "North America", "South America", "Oceania"};
        int minPopulation = Integer.MAX_VALUE;
        String lowestRegion = "";

        for (int i = 0; i < regions.length; i++) {
            int total = regions[i].totalPopulation(2024);
            if (total < minPopulation) {
                minPopulation = total;
                lowestRegion = regionNames[i];
            }
        }
        System.out.println("Region with the lowest population: " + lowestRegion + " (Population: " + minPopulation + ")");
    }
    public void findExtremeGrowthRates() {
        City highestGrowth = null, lowestGrowth = null;
        double maxGrowth = Double.NEGATIVE_INFINITY, minGrowth = Double.POSITIVE_INFINITY;

        for (CityList region : new CityList[]{asia, europe, africa, northAmerica, southAmerica, oceania}) {
            City current = region.head;
            while (current != null) {
                double growthRate = current.calculateGrowthRate();
                if (growthRate > maxGrowth) {
                    maxGrowth = growthRate;
                    highestGrowth = current;
                }
                if (growthRate < minGrowth) {
                    minGrowth = growthRate;
                    lowestGrowth = current;
                }
                current = current.next;
            }
        }

        if (highestGrowth != null) {
            System.out.println("City with the highest growth rate: " + highestGrowth.cityName + " (" + maxGrowth + "%)");
        }
        if (lowestGrowth != null) {
            System.out.println("City with the lowest growth rate: " + lowestGrowth.cityName + " (" + minGrowth + "%)");
        }
    }

    public void findMedianCities() {
        identifyMedianCityInRegion(asia, "Asia");
        identifyMedianCityInRegion(europe, "Europe");
        identifyMedianCityInRegion(africa, "Africa");
        identifyMedianCityInRegion(northAmerica, "North America");
        identifyMedianCityInRegion(southAmerica, "South America");
        identifyMedianCityInRegion(oceania, "Oceania");
    }

    private void identifyMedianCityInRegion(CityList continent, String continentName) {
        City median = continent.findMedian();
        System.out.println("Median city in " + continentName + ": " + (median != null ? median : "No data"));
    }

    public static void main(String[] args) {
        PopulationAnalysis analysis = new PopulationAnalysis();
        Scanner scanner = new Scanner(System.in);

        try {
            analysis.loadData("C:\\Users\\Husnaak Mansoor\\Desktop\\DSA Bootcamp\\PBL\\src\\Population.csv");
            analysis.calculateContinentPopulations();
            boolean exit = false;
            while (!exit) {
                System.out.println("\nSelect an option:");
                System.out.println("1 - List cities whose population shrank in 2024");
                System.out.println("2 - Find the continent with the lowest total population");
                System.out.println("3 - Which city has the highest growth rate and which city has the lowest growth rate");
                System.out.println("4 - List the cities which are at the middle of the stacks of each continent");
                System.out.println("5 - Exit");
                int choice = scanner.nextInt();
                switch (choice) {
                    case 1 -> analysis.displayShrinkingCities();
                    case 2 -> analysis.findRegionWithLowestPopulation();
                    case 3 -> analysis.findExtremeGrowthRates();
                    case 4 -> analysis.findMedianCities();
                    case 5 -> exit = true;
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
