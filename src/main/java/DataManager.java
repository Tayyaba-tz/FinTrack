import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.TreeMap;
import java.util.Set;

// Enhanced DataManager to integrate with backend analytics and Alpha Vantage API
public class DataManager {

    private static final String API_KEY = "IFL41493GQ9D7AOO";
    private static final String ALPHA_VANTAGE_BASE_URL = "https://www.alphavantage.co/query";
    private static final SimpleDateFormat API_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    // Static lists to store user\"s assets
    private static final List<InvestedAsset> investedAssets = new ArrayList<>();
    private static final List<String> interestedAssets = new ArrayList<>(); // Store names or unique identifiers
    
    // Backend integration components
    private static FileManager fileManager;
    private static PricePredictor pricePredictor;
    
    // Available assets from backend
    private static Map<String, Commodity> availableCommodities = new HashMap<>();
    private static Map<String, Currency> availableCurrencies = new HashMap<>();
    private static Map<String, Index> availableIndices = new HashMap<>();
    
    // Timeframes for analysis
    private static Map<String, Integer> timeframes;
    
    // Initialize the data manager with backend components
    static {
        try {
            fileManager = new FileManager();
            pricePredictor = new PricePredictor();
            
            // Load available assets
            loadAvailableAssets();
            
            // Get timeframes from PricePredictor
            timeframes = PricePredictor.getAvailableTimeframes();
            
        } catch (Exception e) {
            System.err.println("Error initializing DataManager: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Helper method to make API calls
    private static JSONObject makeApiCall(String function, String symbol, String market, String fromCurrency, String toCurrency) throws IOException {
        StringBuilder apiUrlBuilder = new StringBuilder(ALPHA_VANTAGE_BASE_URL);
        apiUrlBuilder.append("?function=").append(function);

        if (symbol != null && !symbol.isEmpty()) {
            apiUrlBuilder.append("&symbol=").append(symbol);
        }
        if (market != null && !market.isEmpty()) {
            apiUrlBuilder.append("&market=").append(market);
        }
        if (fromCurrency != null && !fromCurrency.isEmpty()) {
            apiUrlBuilder.append("&from_currency=").append(fromCurrency);
        }
        if (toCurrency != null && !toCurrency.isEmpty()) {
            apiUrlBuilder.append("&to_currency=").append(toCurrency);
        }
        apiUrlBuilder.append("&apikey=").append(API_KEY);

        URL url = new URL(apiUrlBuilder.toString());
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder jsonResponse = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
                jsonResponse.append(inputLine);
        }
        in.close();

        return new JSONObject(jsonResponse.toString());
    }

    // Load available assets from backend
    private static void loadAvailableAssets() {
        try {
            // Load commodities
            loadCommodity("gold", "XAU"); // Symbol for Gold
            loadCommodity("silver", "XAG"); // Symbol for Silver
            loadCommodity("platinum", "XPT"); // Symbol for Platinum
            
            // Load currencies
            loadCurrency("usd_pkr", "USD", "PKR");
            loadCurrency("usd_aed", "USD", "AED");
            loadCurrency("usd_eur", "USD", "EUR");
            loadCurrency("usd_jpy", "USD", "JPY");
            loadCurrency("gbp_usd", "GBP", "USD");
            loadCurrency("eur_gbp", "EUR", "GBP");
            
            // Load indices (Alpha Vantage uses stock symbols for indices)
            loadIndex("sandp500", "SPX"); // S&P 500
            loadIndex("NASDAQ", "NDAQ"); // NASDAQ Composite
            loadIndex("FTSE 100", "^FTSE"); // FTSE 100
            loadIndex("DAX", "^GDAXI"); // DAX
            loadIndex("Nikkei 225", "^N225"); // Nikkei 225
            
        } catch (Exception e) {
            System.err.println("Error loading assets: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Helper methods to load specific asset types
    private static void loadCommodity(String name, String symbol) throws IOException, ParseException {
        Commodity commodity = null;
        try {
            commodity = fileManager.loadCommodity(name);
        } catch (IOException e) {
            System.out.println("Commodity file not found for " + name + ". Fetching from API...");
            // Fetch from API if file not found
            JSONObject apiResponse = makeApiCall("TIME_SERIES_DAILY", symbol, null, null, null);
            if (apiResponse.has("Time Series (Daily)")) {
                Map<Date, Double> prices = parseDailyTimeSeries(apiResponse.getJSONObject("Time Series (Daily)"));
                commodity = new Commodity(name, prices);
                fileManager.savePricesToJSON(String.format("commodities_%s.json", name), prices);
            } else {
                System.err.println("Error fetching commodity data for " + name + ": " + apiResponse.toString());
                // Do not add commodity if API call fails
            }
        }
        if (commodity != null) {
            availableCommodities.put(name, commodity);
        }
    }
    
    private static void loadCurrency(String pair, String fromCurrency, String toCurrency) throws IOException, ParseException {
        Currency currency = null;
        try {
            currency = fileManager.loadCurrency(pair);
        } catch (IOException e) {
            System.out.println("Currency file not found for " + pair + ". Fetching from API...");
            // Fetch from API if file not found
            JSONObject apiResponse = makeApiCall("FX_DAILY", null, null, fromCurrency, toCurrency);
            if (apiResponse.has("Time Series FX (Daily)")) {
                Map<Date, Double> prices = parseDailyFxTimeSeries(apiResponse.getJSONObject("Time Series FX (Daily)"));
                currency = new Currency(pair, prices, fromCurrency, toCurrency);
                fileManager.savePricesToJSON(String.format("currency_%s.json", pair), prices);
            } else {
                System.err.println("Error fetching currency data for " + pair + ": " + apiResponse.toString());
                // Do not add currency if API call fails
            }
        }
        if (currency != null) {
            availableCurrencies.put(pair, currency);
        }
    }
    
    private static void loadIndex(String name, String symbol) throws IOException, ParseException {
        Index index = null;
        try {
            index = fileManager.loadIndex(name);
        } catch (IOException e) {
            System.out.println("Index file not found for " + name + ". Fetching from API...");
            // Fetch from API if file not found
            JSONObject apiResponse = makeApiCall("TIME_SERIES_DAILY", symbol, null, null, null);
            if (apiResponse.has("Time Series (Daily)")) {
                Map<Date, Double> prices = parseDailyTimeSeries(apiResponse.getJSONObject("Time Series (Daily)"));
                index = new Index(name, prices);
                fileManager.savePricesToJSON(String.format("index_%s.json", name), prices);
            } else {
                System.err.println("Error fetching index data for " + name + ": " + apiResponse.toString());
                // Do not add index if API call fails
            }
        }
        if (index != null) {
            availableIndices.put(name, index);
        }
    }

    // Helper to parse daily time series data (for stocks/commodities/indices)
    private static Map<Date, Double> parseDailyTimeSeries(JSONObject timeSeries) throws ParseException {
        Map<Date, Double> prices = new TreeMap<>();
        for (String dateStr : timeSeries.keySet()) {
            JSONObject dayData = timeSeries.getJSONObject(dateStr);
            double closingPrice = dayData.getDouble("4. close");
            prices.put(API_DATE_FORMAT.parse(dateStr), closingPrice);
        }
        return prices;
    }

    // Helper to parse daily FX time series data
    private static Map<Date, Double> parseDailyFxTimeSeries(JSONObject timeSeries) throws ParseException {
        Map<Date, Double> prices = new TreeMap<>();
        for (String dateStr : timeSeries.keySet()) {
            JSONObject dayData = timeSeries.getJSONObject(dateStr);
            double closingPrice = dayData.getDouble("4. close");
            prices.put(API_DATE_FORMAT.parse(dateStr), closingPrice);
        }
        return prices;
    }

    // --- Invested Assets Methods ---
    public static void addInvestedAsset(InvestedAsset asset) {
        investedAssets.add(asset);
        System.out.println("Added Investment: " + asset);
    }

    public static List<InvestedAsset> getInvestedAssets() {
        return new ArrayList<>(investedAssets); // Return a copy to prevent external modification
    }

    public static void deleteInvestedAsset(int index) {
        if (index >= 0 && index < investedAssets.size()) {
            InvestedAsset removedAsset = investedAssets.remove(index);
            System.out.println("Removed Investment: " + removedAsset);
        }
    }

    public static void updateInvestedAsset(int index, InvestedAsset updatedAsset) {
        if (index >= 0 && index < investedAssets.size()) {
            investedAssets.set(index, updatedAsset);
            System.out.println("Updated Investment: " + updatedAsset);
        }
    }

    // --- Interested Assets (Watchlist) Methods ---
    public static void addInterestedAsset(String assetName) {
        if (!interestedAssets.contains(assetName)) {
            interestedAssets.add(assetName);
            System.out.println("Added to Watchlist: " + assetName);
        }
    }

    public static List<String> getInterestedAssets() {
        return new ArrayList<>(interestedAssets); // Return a copy
    }

    public static void deleteInterestedAsset(int index) {
        if (index >= 0 && index < interestedAssets.size()) {
            String removedAsset = interestedAssets.remove(index);
            System.out.println("Removed from Watchlist: " + removedAsset);
        }
    }

    public static void updateInterestedAsset(int index, String updatedAssetName) {
        if (index >= 0 && index < interestedAssets.size()) {
            interestedAssets.set(index, updatedAssetName);
            System.out.println("Updated Watchlist item: " + updatedAssetName);
        }
    }
    
    // --- Backend Integration Methods ---
    
    // Get available commodities for dropdown
    public static String[] getAvailableCommodityNames() {
        return availableCommodities.keySet().toArray(new String[0]);
    }
    
    // Get available currencies for dropdown
    public static String[] getAvailableCurrencyPairs() {
        return availableCurrencies.keySet().toArray(new String[0]);
    }
    
    // Get available individual currencies for conversion dropdowns
    public static String[] getAvailableIndividualCurrencies() {
        Set<String> currencies = new java.util.HashSet<>();
        for (Currency currency : availableCurrencies.values()) {
            currencies.add(currency.getBaseCurrency());
            currencies.add(currency.getQuoteCurrency());
        }
        return currencies.toArray(new String[0]);
    }
    
    // Get available indices for dropdown
    public static String[] getAvailableIndexNames() {
        return availableIndices.keySet().toArray(new String[0]);
    }
    
    // Get timeframe names for dropdown
    public static String[] getTimeframeNames() {
        return timeframes.keySet().toArray(new String[0]);
    }
    
    // Get timeframe days for a given timeframe name
    public static int getTimeframeDays(String timeframeName) {
        return timeframes.getOrDefault(timeframeName, 30); // Default to 30 days
    }
    
    // Analyze commodity for UI display
    public static Map<String, Object> analyzeCommodity(String commodityName, String timeframeName) {
        Commodity commodity = availableCommodities.get(commodityName);
        if (commodity == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Commodity not found: " + commodityName);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(commodity, days);
    }
    
    // Analyze currency for UI display
    public static Map<String, Object> analyzeCurrency(String currencyPair, String timeframeName) {
        Currency currency = availableCurrencies.get(currencyPair);
        if (currency == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Currency pair not found: " + currencyPair);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(currency, days);
    }
    
    // Analyze index for UI display
    public static Map<String, Object> analyzeIndex(String indexName, String timeframeName) {
        Index index = availableIndices.get(indexName);
        if (index == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Index not found: " + indexName);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(index, days);
    }
    
    // Get conversion rates between commodities and currencies (mock implementation)
    public static double getConversionRate(String commodityName, String currencyCode) {
        // Mock conversion rates - in a real app, these would come from an API or database
        Map<String, Map<String, Double>> mockRates = new HashMap<>();
        
        Map<String, Double> goldRates = new HashMap<>();
        goldRates.put("USD", 106.64);
        goldRates.put("PKR", 1.36);
        goldRates.put("AED", 391.76);
        goldRates.put("EUR", 94.01);
        goldRates.put("GBP", 78.63);
        goldRates.put("JPY", 15349.14);
        mockRates.put("gold", goldRates);
        
        Map<String, Double> silverRates = new HashMap<>();
        silverRates.put("USD", 1.07);
        silverRates.put("PKR", 302.37);
        silverRates.put("AED", 3.93);
        silverRates.put("EUR", 0.94);
        silverRates.put("GBP", 0.787935);
        silverRates.put("JPY", 154.87);
        mockRates.put("silver", silverRates);
        
        Map<String, Double> platinumRates = new HashMap<>();
        platinumRates.put("USD", 34.78);
        platinumRates.put("PKR", 9846.37);
        platinumRates.put("AED", 127.76);
        platinumRates.put("EUR", 30.06);
        platinumRates.put("GBP", 25.65);
        platinumRates.put("JPY", 5068.11);
        mockRates.put("platinum", platinumRates);
        
        // Return the rate if available, otherwise default to 1.0
        return mockRates.getOrDefault(commodityName, new HashMap<>()).getOrDefault(currencyCode, 1.0);
    }
    
    // Get graph data for an asset
    public static List<Double> getGraphData(String assetType, String assetName, String timeframeName) {
        Asset asset = null;
        
        // Get the appropriate asset
        switch (assetType.toLowerCase()) {
            case "commodity":
                asset = availableCommodities.get(assetName);
                break;
            case "currency":
                asset = availableCurrencies.get(assetName);
                break;
            case "index":
                asset = availableIndices.get(assetName);
                break;
        }
        
        if (asset == null) {
            return new ArrayList<>(); // Return empty list if asset not found
        }
        
        // Analyze and get graph data
        int days = getTimeframeDays(timeframeName);
        Map<String, Object> analysis = pricePredictor.analyzeAssetForUI(asset, days);
        
        @SuppressWarnings("unchecked")
        List<Double> graphData = (List<Double>) analysis.getOrDefault("graphData", new ArrayList<>());
        return graphData;
    }
    
    // Method to update daily prices from API
    public static void updateDailyPrices() {
        System.out.println("Updating daily prices from API...");
        try {
            // Update commodities
            for (Map.Entry<String, Commodity> entry : availableCommodities.entrySet()) {
                String name = entry.getKey();
                String symbol = getCommoditySymbol(name); // Helper to get symbol
                JSONObject apiResponse = makeApiCall("TIME_SERIES_DAILY", symbol, null, null, null);
                if (apiResponse.has("Time Series (Daily)")) {
                    Map<Date, Double> prices = parseDailyTimeSeries(apiResponse.getJSONObject("Time Series (Daily)"));
                    availableCommodities.put(name, new Commodity(name, prices));
                    fileManager.savePricesToJSON(String.format("commodities_%s.json", name), prices);
                } else {
                    System.err.println("Error updating commodity data for " + name + ": " + apiResponse.toString());
                }
            }

            // Update currencies
            for (Map.Entry<String, Currency> entry : availableCurrencies.entrySet()) {
                String pair = entry.getKey();
                String fromCurrency = entry.getValue().getBaseCurrency();
                String toCurrency = entry.getValue().getQuoteCurrency();
                JSONObject apiResponse = makeApiCall("FX_DAILY", null, null, fromCurrency, toCurrency);
                if (apiResponse.has("Time Series FX (Daily)")) {
                    Map<Date, Double> prices = parseDailyFxTimeSeries(apiResponse.getJSONObject("Time Series FX (Daily)"));
                    availableCurrencies.put(pair, new Currency(pair, prices, fromCurrency, toCurrency));
                    fileManager.savePricesToJSON(String.format("currency_%s.json", pair), prices);
                } else {
                    System.err.println("Error updating currency data for " + pair + ": " + apiResponse.toString());
                }
            }

            // Update indices
            for (Map.Entry<String, Index> entry : availableIndices.entrySet()) {
                String name = entry.getKey();
                String symbol = getIndexSymbol(name); // Helper to get symbol
                JSONObject apiResponse = makeApiCall("TIME_SERIES_DAILY", symbol, null, null, null);
                if (apiResponse.has("Time Series (Daily)")) {
                    Map<Date, Double> prices = parseDailyTimeSeries(apiResponse.getJSONObject("Time Series (Daily)"));
                    availableIndices.put(name, new Index(name, prices));
                    fileManager.savePricesToJSON(String.format("index_%s.json", name), prices);
                } else {
                    System.err.println("Error updating index data for " + name + ": " + apiResponse.toString());
                }
            }
            System.out.println("Daily prices updated successfully.");
        } catch (Exception e) {
            System.err.println("Error updating daily prices: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper to get commodity symbol from name
    private static String getCommoditySymbol(String name) {
        switch (name.toLowerCase()) {
            case "gold": return "XAU";
            case "silver": return "XAG";
            case "platinum": return "XPT";
            default: return "";
        }
    }

    // Helper to get index symbol from name
    private static String getIndexSymbol(String name) {
        switch (name.toLowerCase()) {
            case "sandp500": return "SPX";
            case "nasdaq": return "NDAQ";
            case "ftse 100": return "^FTSE";
            case "dax": return "^GDAXI";
            case "nikkei 225": return "^N225";
            default: return "";
        }
    }
}


