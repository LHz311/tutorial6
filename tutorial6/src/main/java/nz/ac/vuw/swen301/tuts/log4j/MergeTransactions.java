package nz.ac.vuw.swen301.tuts.log4j;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MergeTransactions {
    private static final Logger FILE_LOGGER = Logger.getLogger("FILE");
    private static final Logger TRANS_LOGGER = Logger.getLogger("TRANSACTIONS");

    private static DateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");
    private static NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.getDefault());

    public static void main(String[] args) {
        // 加载CSV格式的Log4J配置文件
        PropertyConfigurator.configure("src/main/resources/log4j.properties");

        List<Purchase> transactions = new ArrayList<>();

        readData("transactions1.csv", transactions);
        readData("transactions2.csv", transactions);
        readData("transactions3.csv", transactions);
        readData("transactions4.csv", transactions);

        TRANS_LOGGER.info(transactions.size() + " transactions imported");
        TRANS_LOGGER.info("total value: " + CURRENCY_FORMAT.format(computeTotalValue(transactions)));
        TRANS_LOGGER.info("max value: " + CURRENCY_FORMAT.format(computeMaxValue(transactions)));
    }

    private static double computeTotalValue(List<Purchase> transactions) {
        double total = 0.0;
        for (Purchase p : transactions) {
            total += p.getAmount();
        }
        return total;
    }

    private static double computeMaxValue(List<Purchase> transactions) {
        double max = 0.0;
        for (Purchase p : transactions) {
            max = Math.max(max, p.getAmount());
        }
        return max;
    }

    private static void readData(String fileName, List<Purchase> transactions) {
        FILE_LOGGER.info("import data from " + fileName);
        BufferedReader reader = null;
        String line = null;
        try {
            reader = new BufferedReader(new FileReader(fileName));
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Purchase purchase = new Purchase(
                        values[0],
                        Double.parseDouble(values[1]),
                        DATE_FORMAT.parse(values[2])
                );
                transactions.add(purchase);
                FILE_LOGGER.debug("imported transaction " + purchase);
            }
        } catch (FileNotFoundException x) {
            FILE_LOGGER.warn("file " + fileName + " does not exist - skip", x);
        } catch (IOException x) {
            FILE_LOGGER.error("problem reading file " + fileName, x);
        } catch (ParseException x) {
            FILE_LOGGER.error("cannot parse date from string: " + line, x);
        } catch (NumberFormatException x) {
            FILE_LOGGER.error("cannot parse double from string: " + line, x);
        } catch (Exception x) {
            FILE_LOGGER.error("exception reading file " + fileName + ", line: " + line, x);
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                FILE_LOGGER.error("cannot close reader for " + fileName, e);
            }
        }
    }
}