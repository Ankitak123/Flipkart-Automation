package demo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.Keys;
import java.util.ArrayList;

public class TestCases {

    WebDriver driver;
    WebDriverWait wait;
    //start browser
    public void startBrowser() {
        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");
        System.setProperty("webdriver.chrome.logfile", "build/chromedriver.log");

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openSite() {
        driver.get("https://www.flipkart.com/");
    }

    public void searchProduct(String product) {

        WebElement searchBox = driver.findElement(By.name("q"));

        searchBox.clear();
        searchBox.sendKeys(product);
        searchBox.sendKeys(Keys.ENTER);

        System.out.println("Searching for : " + product);
    }

    @Test
    public void testCase01() throws InterruptedException {

        startBrowser();
        openSite();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@role='button']"))).click();

        searchProduct("Washing Machine");
        Thread.sleep(3000);
        driver.findElement(By.tagName("body")).click();

        driver.findElement(By.xpath("//div[text()='Popularity']")).click();

        List<WebElement> ratings = driver.findElements(By.xpath("//div[@class='MKiFS6']"));

        int count = 0;

        for (WebElement r : ratings) {
            double rating = Double.parseDouble(r.getText());

            if (rating <= 4.0) {
                count++;
            }
        }

        System.out.println("Items with rating <= 4 stars: " + count);

        driver.quit();
    }

    @Test
    public void testCase02() throws InterruptedException {

        startBrowser();
        openSite();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@role='button']"))).click();

        searchProduct("iPhone");
        Thread.sleep(3000);
        driver.findElement(By.tagName("body")).click();

        List<WebElement> titles = driver.findElements(By.xpath("//div[@class='RG5Slk']"));
        List<WebElement> discounts = driver.findElements(By.xpath("//div[@class='HQe8jr']/span"));

        for (int i = 0; i < discounts.size(); i++) {

            String discountText = discounts.get(i).getText();

            discountText = discountText.replace("% off", "").trim();

            int discount = Integer.parseInt(discountText);

            if (discount > 17) {
                System.out.println(titles.get(i).getText());
                System.out.println("Discount: " + discount + "%");
            }
        }

        driver.quit();
    }

    @Test
    public void testCase03() {

        startBrowser();
        openSite();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@role='button']"))).click();

        searchProduct("Coffee Mug");

        driver.findElement(By.xpath("//div[@class='buvtMR' and contains(text(),'4')]")).click();

        List<WebElement> products = driver.findElements(By.xpath("//div[contains(@class, '_35jY8N')]"));

        // List to store product data for sorting
        List<ProductData> productList = new ArrayList<>();

        System.out.println("Processing " + products.size() + " products...");

        // Extract data from each product
        for (WebElement product : products) {

            String title = "Title Not Found";
            String imageURL = "Image URL Not Found";
            String reviewText = "0";

            try {
                title = product.findElement(By.xpath(".//a[@class='pIpigb']"))
                        .getAttribute("title");
            } catch (Exception e) {
            }

            try {
                imageURL = product.findElement(By.xpath(".//img[@class='UCc1lI']"))
                        .getAttribute("src");
            } catch (Exception e) {
            }

            try {
                reviewText = product.findElement(By.xpath(".//span[@class='PvbNMB']"))
                        .getText();
            } catch (Exception e) {
            }

            int reviewCount = 0;

            try {
                String cleanReview = reviewText.replace("(", "")
                        .replace(")", "")
                        .replace(",", "")
                        .trim();

                reviewCount = Integer.parseInt(cleanReview);
            } catch (Exception e) {
                continue;
            }

            productList.add(new ProductData(title, imageURL, reviewCount));
        }
    }

    static class ProductData {

        private String title;
        private String imageURL;
        private int reviewCount;

        public ProductData(String title, String imageURL, int reviewCount) {
            this.title = title;
            this.imageURL = imageURL;
            this.reviewCount = reviewCount;
        }

        public String getTitle() {
            return title;
        }

        public String getImageURL() {
            return imageURL;
        }

        public int getReviewCount() {
            return reviewCount;
        }
    }
}