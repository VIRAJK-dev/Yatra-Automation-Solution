package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub

		ChromeOptions options = new ChromeOptions();
		options.addArguments("--disable-notifications");

		options.addArguments("--start-maximized");

		WebDriver driver = new ChromeDriver(options);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		driver.get("https://www.yatra.com/");

		By popUpLocator = By.xpath("//div[contains(@class,\"style_popup\")][1]");
//		By crossLocator = By.xpath("//img[@alt=\"cross\"]");

		try {
			WebElement popUpElement = wait.until(ExpectedConditions.visibilityOfElementLocated(popUpLocator));
			WebElement crossButton = popUpElement.findElement(By.xpath(".//img[@alt=\"cross\"]"));
			crossButton.click();
		}

		catch (Exception e) {

			System.out.println();
			// TODO: handle exception
		}

		By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");

		WebElement departureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();

		WebElement currentMonthWebElement = selectMonthFromCalendar(wait, 0);
		WebElement nextMonthWebElement = selectMonthFromCalendar(wait, 1);

		Thread.sleep(2000);

		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);
		System.out.println(lowestPriceForCurrentMonth);
		System.out.println(lowestPriceForNextMonth);

		compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);

	}

	public static String getMeLowestPrice(WebElement monthWebElement) {
		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content \")]");

		List<WebElement> septemberPriceList = monthWebElement.findElements(priceLocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;

		for (WebElement price : septemberPriceList) {
//			System.out.println(price.getText());
			String priceString = price.getText();

			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");
//			System.out.println(priceString);
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}

		}
//		System.out.println(lowestPrice);
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));
//		System.out.println(dateElement.getAttribute("aria-label"));

		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestPrice;
		return result;

	}

	public static WebElement selectMonthFromCalendar(WebDriverWait wait, int index) {
		By calendarMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> calendarMonthList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));

		System.out.println(calendarMonthList.size());

		WebElement monthCalendarWebElement = calendarMonthList.get(index);
		return monthCalendarWebElement;
	}

	public static void compareTwoMonthsPrices(String currentMonthPrice, String nextMonthPrice) {
		int currentMonthRSIndex = currentMonthPrice.indexOf("Rs");
		int nextMonthRSIndex = nextMonthPrice.indexOf("Rs");
		System.out.println(currentMonthRSIndex);
		System.out.println(nextMonthRSIndex);

		String currentPrice = currentMonthPrice.substring(currentMonthRSIndex + 2);
		String nextPrice = nextMonthPrice.substring(nextMonthRSIndex + 2);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current < next) {
			System.out.println("The lowest price for two months is " + current);
		} else if (current == next) {
			System.out.println("Price is equal for both months select whatever you prefer");
		}

		else {
			System.out.println("The lowest price for two months is " + next);
		}

	}

}
