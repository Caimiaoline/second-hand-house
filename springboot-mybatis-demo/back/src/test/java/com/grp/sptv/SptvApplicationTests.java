package com.grp.sptv;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.net.http.HttpRequest.BodyPublishers;
import com.fasterxml.jackson.core.type.TypeReference;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.*;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@SpringBootTest
class SptvApplicationTests {

	@Test
	void contextLoads() {
		// 创建HttpClient实例
		HttpClient client = HttpClient.newHttpClient();

		// 请求的URL
		String baseUrl = "https://platform.fatsecret.com/api-demo/foods-search";

		// 从当前目录下读取 dataInfo.txt 文件
		Path dataInfoPath = Paths.get("./dataInfo.txt");
		List<String> foodItems = new ArrayList<>();
		try {
			// 读取文件内容，并按空格分割成多个食物名称
			String fileContent = Files.readString(dataInfoPath, StandardCharsets.UTF_8);
			foodItems = Arrays.asList(fileContent.split("\\s+")); // 按空格分割
		} catch (IOException e) {
			System.err.println("Error reading dataInfo.txt: " + e.getMessage());
			return; // 如果读取文件失败，直接退出
		}
//		https://platform.fatsecret.com/api-demo/foods-get?foodId=1649
		// 遍历每个食物名称
		for (String originalString : foodItems) {
			int i = 1; // 用于记录总页数
			String encodedString = "";
			try {
				// URL 编码
				encodedString = URLEncoder.encode(originalString, "UTF-8"); // 指定编码为 UTF-8
				System.out.println("Encoded URL for food: " + encodedString);
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}

			// 循环发送不同的 PageNumber 参数
			for (int pageNumber = 1; pageNumber <= i; pageNumber++) {
				// 设置动态 PageNumber 并构造请求体
				String requestBody = String.join("&",
						"LanguageLocale=zh",
						"MarketLocale=CN",
						"PageNumber=" + pageNumber,
						"SearchTerm=" + encodedString, // URL 编码的食物名称
						"Token=CfDJ8BPT8Y-3o7FDkRiB4ECfYY-j1nnKYqB9qQJdKW9rc5SCkTI3CC2cB50vFLUtnzZQmwoR-R47QYbHIMnwCOcwWldosGrSmw5arWepGHrQ1vZBK2Z_pRP-qx_D8OyB8MqJWM4uUo-4MkbPrReg-UBsFYCjuQKsKke0i3AYFSNNBcSqHmx2SQoIHz9UBGCj1Nu9wA",
						"FatSecret.AntiForgery=CfDJ8BPT8Y-3o7FDkRiB4ECfYY8aIJsK1aCpNgcBShNya73cd3DWZlAFQpHmJQWqHqp4aUkqdGMp2yKYc7C7AIIGu0x2sqO33z1uDQpNzmq3IjN4IWo3iZWE1F_vBF5oO_cW5-fedPnPY_LE36Rd7C7hK9A"
				);
				String cookie = "CdnSignedValidation=false; BbClientCalenderTimeZone=Asia/Shanghai; BbClientDownloadExecuting=false; COOKIE_CONSENT_ACCEPTED=true; BbRouter=expires:1737717413,id:1C6CCA82ED57445FE562C06E3548D708,signature:2369d6c542bd474e7f4a79bb91fccd72d624ab4461747ff5742d84b4df40a594,site:a9699667-780d-4e54-bdfd-136eb38e8da4,v:2,xsrf:925849fb-db21-4397-a34c-51c3520dd6f1; JSESSIONID=B6AA7903F48BE8CD0623DED1F59FED42; _ga=GA1.1.41069523.1737715624; FatSecret.AntiForgery=CfDJ8BPT8Y-3o7FDkRiB4ECfYY99tbt1zTkVv8p270SY9MO2SyBgnoP2bfNSuH_0AkpWFnTkkj7ikLxpif2efA36zoIppHZKQs-xMwzeOyaEu3b7qvs8t0d6IydkSieFwoUUBwupriEvmJPjdCd4ZO-X55c; FatSecret.API.Consent=yes; FatSecret.API=CfDJ8BPT8Y-3o7FDkRiB4ECfYY8ic8RaQUqdzDC3DCLZ-1NjYn7ObFaKG4MIhbxx4FQ-bAscg4QEPQrWrWQry4Aq3GYBWZFM9ElK6RzI6be8pTQ8jGRy9Mp5QE-sJGtgABu_a1OQDTfPr9V8SLIaprOrut5JPA9UUv542LwLuAaulQ3YmprjC-ShpRWKnQPpqlfmZjOH2LaRvD_vmn4pKa9Jem-NTiYp4Kdqyd1cGrtIPlUXRRcxbDvpxqGlDxzSReg3-ijnjQ67IyqVJ2i-aWi092JKP8xeqUECbGBddjniEVKQu-X81RnC55o8fcGU7RuLebRw6QQPTprILIM5o7kn32G4DF2bXk9MmlO9tPcq7FAthh0cvcJLXXCnTgqr7Z1vqdQdGJXJzjcazmk4SIf42hLBS8_bPJkPfW_Jn0e-If1NdZ4q8UNQNZBegER64WRjo5gTUjssyjVDS3w4LMpCc9h_394B_G-gOR0Gmp301d2Yr0lx-DmS5f3vMfKwVjL3J41-r3PGwkYJiMqOXVovHROxyCIzHuZMEEFcogNiuhyE-7XEmF-q1G2G3wIemON5EEcfGVOGdQ4wQ8gPDAflGgGTMvgbRJFri60H9WtdqEj5__nmt9jjKL_-GRo2jj2ZP3UA4DEeQ0vesX1Kt5cHAqKIf2C7_FM0uGuyrG8TITR2kPL-6vOUzK6XgfxZ83h-UwKMI-UFvy8PEV05R6cvVU1Zq6mzmkjvFZabzVYZ378g12IVQWAQiirxo6xdMPdCtA; _gcl_au=1.1.2105454295.1737715625.1333796754.1737723625.1737726420; _ga_JV8XDQWEQH=GS1.1.1737813479.7.1.1737813492.47.0.0; DemoToken=CfDJ8BPT8Y-3o7FDkRiB4ECfYY-j1nnKYqB9qQJdKW9rc5SCkTI3CC2cB50vFLUtnzZQmwoR-R47QYbHIMnwCOcwWldosGrSmw5arWepGHrQ1vZBK2Z_pRP-qx_D8OyB8MqJWM4uUo-4MkbPrReg-UBsFYCjuQKsKke0i3AYFSNNBcSqHmx2SQoIHz9UBGCj1Nu9wA; AWSALB=oALx6XZfVVbYTmeoJ4WvIK1XkpwioQcnE3/c2BHrNeBs5gAjlJ69cp4qLQcSBqh8k2kVVwVxCOmxwPGU0kGFvfD+NbE3uop5NKL1OY5rMFzVuB+CPTxi3LL/r+87; AWSALBCORS=oALx6XZfVVbYTmeoJ4WvIK1XkpwioQcnE3/c2BHrNeBs5gAjlJ69cp4qLQcSBqh8k2kVVwVxCOmxwPGU0kGFvfD+NbE3uop5NKL1OY5rMFzVuB+CPTxi3LL/r+87";
				// 创建POST请求并添加Header，包括Cookie和User-Agent
				HttpRequest request = HttpRequest.newBuilder()
						.uri(URI.create(baseUrl))
						.header("Content-Type", "application/x-www-form-urlencoded")
						.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
						.header("Cookie", cookie)
						.POST(BodyPublishers.ofString(requestBody))
						.build();
				// 发送请求并处理响应
				try {
					HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
					Document document = Jsoup.parse(response.body());
					if (i == 1) {
						Element divElement = document.selectFirst("div.paging-description.pt-3.pb-1");

						if (divElement != null) {
							// 提取文本并去掉多余空格
							String content = divElement.text().trim();
							System.out.println(content);  // 输出：21 to 20 of 119
							String[] parts = content.split(" ");
							i = Integer.parseInt(parts[parts.length - 1]) / 20 - 1;
						} else {
							System.err.println("总页码数未找到！");
						}
					}
					String fileName = "./data/" + originalString + pageNumber + ".html"; // 文件名
					Files.write(Paths.get(fileName), response.body().getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
					System.out.println("Saved response for " + originalString + " PageNumber=" + pageNumber + " to " + fileName);
				} catch (Exception e) {
					System.err.println("Error while sending request for " + originalString + " PageNumber=" + pageNumber + ": " + e.getMessage());
				}
			}
		}
	}
	@SneakyThrows
	@Test
	void contextLoads2() {
		// 输入和输出目录路径
		String inputDir = "data";   // HTML 文件所在文件夹
		String outputDir = "output"; // 结果文件输出目录

		File inputDirectory = new File(inputDir);
		File outputDirectory = new File(outputDir);

		if (!outputDirectory.exists()) {
			outputDirectory.mkdir(); // 如果输出目录不存在，则创建它
		}

		// 遍历输入目录中的所有 HTML 文件
		for (File file : inputDirectory.listFiles()) {
			if (file.isFile() && file.getName().endsWith(".html")) {
				// 解析 HTML 文件
				Document doc = Jsoup.parse(file, "UTF-8");
				Elements forms = doc.select("form.text-decoration-none.link-group");

				// 创建输出文件
				File outputFile = new File(outputDirectory, file.getName() + ".txt");
				try (FileWriter writer = new FileWriter(outputFile)) {

					for (Element form : forms) {
						// 提取 foodId
						String action = form.attr("action");
						String foodId = extractPattern("foodId=(\\d+)", action);

						// 提取食品名称
						Element foodNameElement = form.selectFirst("div.food-name");
						String foodName = foodNameElement != null ? foodNameElement.text().trim() : "N/A";

						// 提取 food-description 信息
						Element foodDescription = form.selectFirst("div.food-description");
						if (foodDescription != null) {
//							System.out.println("Extracted description: " + foodDescription);
							String description = foodDescription.text();

							// 提取卡路里、脂肪、碳水化物和蛋白质
							String calories = extractPattern("卡路里: ([\\d.]+)千卡", description);
							String fat = extractPattern("脂肪: ([\\d.]+)克", description);
							String carbohydrates = extractPattern("碳水物\\s*:?\\s*([\\d.]+)\\s*[克g]?", description);
							String protein = extractPattern("蛋白质: ([\\d.]+)克", description);

							if (foodId.isEmpty() || foodName.isEmpty() || calories.isEmpty() || fat.isEmpty() || carbohydrates.isEmpty() || protein.isEmpty()) {
								System.err.println("正则匹配时出现N/A");
							}
							else {
								// 写入文件
								writer.write("FoodID:" + foodId + " ");
								writer.write("FoodName:" + foodName + " ");
								writer.write("Calories:" + (calories.isEmpty() ? "N/A" : calories + "kcal") + " ");
								writer.write("Fat:" + (fat.isEmpty() ? "N/A" : fat + "g") + " ");
								writer.write("Carbohydrates:" + (carbohydrates.isEmpty() ? "N/A" : carbohydrates + "g") + " ");
								writer.write("Protein:" + (protein.isEmpty() ? "N/A" : protein + "g") + " ");
								writer.write("\n");
							}

						}
					}

					System.out.println("Processed file: " + file.getName());
				}
			}
		}

		System.out.println("All files processed successfully!");
	}

	@SneakyThrows
	@Test
void contextLoad3() {
		// 1. 获取 output 目录下的所有 txt 文件
		Path outputDir = Paths.get("output/7");
		List<Path> txtFiles = Files.walk(outputDir)
				.filter(path -> path.toString().endsWith(".txt"))
				.collect(Collectors.toList());

		// 2. 遍历每个文件
		for (Path txtFile : txtFiles) {
			List<String> lines = Files.readAllLines(txtFile); // 读取文件内容
			List<String> newLines = new ArrayList<>(); // 用于存储修改后的内容

			for (String line : lines) {
				newLines.add(line); // 先添加原始行

				// 如果行以 FoodID: 开头，提取 FoodID 并执行 API 请求
				if (line.startsWith("FoodID:")) {
					String foodId = line.split(" ")[0].split(":")[1].trim(); // 提取 FoodID

					// 调用 API 并获取结果
					String apiResult = fetchNutritionData(foodId);

					// 将结果添加到原行的下一行
					newLines.add(apiResult);
				}
			}

			// 3. 将修改后的内容写回文件
			Files.write(txtFile, newLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		}
	}
	@SneakyThrows
	@Test
	void contextLoad4(){
		// 1. 获取 output 目录下的所有 txt 文件
		Path outputDir = Paths.get("outputtest");
		List<Path> txtFiles = Files.walk(outputDir)
				.filter(path -> path.toString().endsWith(".txt"))
				.collect(Collectors.toList());

		// 2. 遍历每个文件
		for (Path txtFile : txtFiles) {
			List<String> lines = Files.readAllLines(txtFile); // 读取文件内容
			List<String> newLines = new ArrayList<>(); // 用于存储修改后的内容

			for (String line : lines) {
				newLines.add(line); // 先添加原始行

				// 如果行以 FoodID: 开头，提取 FoodID 并执行 API 请求
				if (line.startsWith("FoodID:")) {
					String foodId = line.split(" ")[0].split(":")[1].trim(); // 提取 FoodID

					// 调用 API 并获取结果
					String apiResult = fetchNutritionData(foodId);

					// 将结果添加到原行的下一行
					newLines.add(apiResult);
				}
			}

			// 3. 将修改后的内容写回文件
			Files.write(txtFile, newLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		}
	}
	// 方法：发送 API 请求并解析响应
	private String fetchNutritionData(String foodId) {
		String baseUrl = "https://platform.fatsecret.com/api-demo/foods-get?foodId=" + foodId;
		System.out.println("baseUrl = " + baseUrl);
		String requestBody = String.join("&",
				"LanguageLocale=zh",
				"MarketLocale=CN",
				"Token=CfDJ8BPT8Y-3o7FDkRiB4ECfYY_3hym0CH-UqSjfGxq0-Nxr2bjHj3Yyal9TdBcEmIzZau_u84DU1C6Gf7uACf0aem1ES50H8XqBDLKG8R81o7wm3PyOfycVlWVPT5qWPhOh4sr09j6hf4wf_qV8wshK_ttpYRxv2EnuVaRbbFApW7DN2ojhDoIBY1mNl85YCbpL-g",
				"FatSecret.AntiForgery=CfDJ8BPT8Y-3o7FDkRiB4ECfYY_D_dI4_czRaQponehwFZfFznKThVZephknuy3OZ85AENAOy-VNp46nrMrnyllf5RGCWo6emVhIT3aSO8x7Tyi6OHjBytA83Hxug8Dhy2FUdBq6Csz8l6ekVBdxDc-GcjA"
		);
		String cookie = "COOKIE_CONSENT_ACCEPTED=true; _ga=GA1.1.41069523.1737715624; FatSecret.API.Consent=yes; _gcl_au=1.1.2105454295.1737715625.1333796754.1737723625.1737726420; FatSecret.AntiForgery=CfDJ8BPT8Y-3o7FDkRiB4ECfYY8co2UvEM1PQ6dKrAVOHxF6OoMi4NdWRVRF1e5A3BPFyYNMsTc9YQXxoWzH-wT3zM0GO1pC4HbLadJFUAuSeOsSkyYLvNqziMH9r9oFK0QS82KR_G6TZKzUgCdIWRf5luM; _ga_JV8XDQWEQH=GS1.1.1738032157.21.0.1738032161.56.0.0; DemoToken=CfDJ8BPT8Y-3o7FDkRiB4ECfYY82hQWNA-gq9ovAIOrlOR87yiLBtQq8qnofzsZFeAcFJxfXCdtp6UWFU9cb_TF7Mbn2_OMPsE02eYe5l3vsbcZrjsfEqeUYgEZh8-aRUlbpIWt9dOsbTsMCd2CRyLr3u6IXTFH0SD1Mh9UB7wS9DbAnDIWubRxnIUWQHik4zF0R6g; AWSALB=qvMMHA8+63uC5wqhPEYZX90qi3yOTN3/H39ozRzp8+UEinNJKjZ71OiJplJJHVH80GfhATzasUvDeeAhfNSO6qyIhNBWsUY6oag904vVxR4cYpDxNlULUs8C/azC; AWSALBCORS=qvMMHA8+63uC5wqhPEYZX90qi3yOTN3/H39ozRzp8+UEinNJKjZ71OiJplJJHVH80GfhATzasUvDeeAhfNSO6qyIhNBWsUY6oag904vVxR4cYpDxNlULUs8C/azC          "; // 省略完整 Cookie

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(baseUrl))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
				.header("Cookie", cookie)
				.POST(BodyPublishers.ofString(requestBody))
				.build();

		try {
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			String html = response.body();
//			System.out.println(html);
			// 解析 HTML 响应，提取营养信息
			return parseNutritionData(html);

		} catch (Exception e) {
			e.printStackTrace();
			System.exit(123);
			return "Error fetching data for FoodID: " + foodId;
		}
	}

	// 方法：解析 HTML 响应中的营养数据
	private String parseNutritionData(String html) {
		// 硬编码的营养物质列表
		String[] nutrients = {
				"Total Fat", "Saturated", "Trans", "Polyunsaturated", "Monounsaturated",
				"Cholesterol", "Sodium", "Total Carbohydrate", "Dietary Fiber", "Sugars",
				"Protein", "Vitamin D", "Calcium", "Iron", "Potassium", "Vitamin A", "Vitamin C"
		};

		// 存储营养物质的解析结果
		Map<String, String[]> nutritionMap = new LinkedHashMap<>();

		// 遍历每个营养物质
		for (int i = 0; i < nutrients.length; i++) {
			String nutrient = nutrients[i];
			int startIndex = html.indexOf(nutrient); // 找到当前物质的位置
			if (i == 0 && startIndex == -1) {
				System.exit(99);
			}
			int endIndex = (i + 1 < nutrients.length) ? html.indexOf(nutrients[i + 1]) : html.length(); // 下一个物质的位置
			System.out.println("startIndex = " + startIndex + " and endIndex = " + endIndex);
			// 如果物质名称未找到，跳过当前物质
			if (startIndex == -1) {
				nutritionMap.put(nutrient, new String[]{"N/A", "N/A"});
				System.err.println("物质名称未找到：" + nutrient);
				continue;
			} else if (endIndex == -1) {
				while (i < nutrients.length) {
					i++;
					endIndex = (i + 1 < nutrients.length) ? html.indexOf(nutrients[i + 1]) : html.length();
					if (endIndex != -1) {
						break;
					}
				}
			}

			// 提取当前物质到下一个物质之间的内容
			String content = html.substring(startIndex + nutrient.length(), endIndex);

			// 默认值
			String value = "N/A";
			String percentage = "N/A";

			// 逐字符解析内容中的数字
			int numberCount = 0;  // 找到的数字数量
			StringBuilder currentNumber = new StringBuilder(); // 当前数字缓冲区

			for (int j = 0; j < content.length(); j++) {
				char c = content.charAt(j);

				// 处理数字或小数点
				if (Character.isDigit(c) || c == '.') {
					currentNumber.append(c);
				} else {
					// 如果当前字符不是数字，但缓冲区有数据，处理当前数字
					if (currentNumber.length() > 0) {
						numberCount++;
						if (numberCount == 1) {
//								value = currentNumber.toString(); // 第一个数字作为含量
							value = currentNumber.toString(); // 第一个数字作为含量

							// 开始查找硬编码单位（g, mg, mcg）
							String unit = null;

							for (int k = j; k < content.length(); k++) {
								// 从当前位置向后逐字符查找指定单位
								if (content.startsWith("mcg", k)) {
									unit = "mcg";
									j = k + 2; // 跳过 mcg 的全部长度（跳到 "g" 的位置）
									break;
								} else if (content.startsWith("mg", k)) {
									unit = "mg";
									j = k + 1; // 跳过 mg 的全部长度（跳到 "g" 的位置）
									break;
								} else if (content.startsWith("g", k)) {
									unit = "g";
									j = k; // 跳过 g 的长度
									break;
								}
							}

							// 如果找到单位，将其拼接到数值后
							if (unit != null) {
								value = value + unit; // 将单位附加到数值后
							}

						} else if (numberCount == 2) {
							percentage = currentNumber.toString(); // 第二个数字作为百分比
						}
						currentNumber.setLength(0); // 清空缓冲区
					}
				}
				// 如果两组数字都找到，结束解析
				if (numberCount == 2) {
					break;
				}
			}
			if (numberCount == 0) {
			}
			// 如果还有未处理的数字（防止最后一位是数字）
			if (currentNumber.length() > 0) {
				numberCount++;
				if (numberCount == 1) {
					value = currentNumber.toString();
				}
				else if (numberCount == 2) {
					percentage = currentNumber.toString();
				}
			}

			// 保存结果
			nutritionMap.put(nutrient, new String[]{value, percentage});
		}

		// 输出结果
//		System.out.println("Nutrition Facts:");
		StringBuilder result = new StringBuilder();

		for (Map.Entry<String, String[]> entry : nutritionMap.entrySet()) {
			String nutrient = entry.getKey();
			String value = entry.getValue()[0];
			String percentage = entry.getValue()[1];
			result.append(String.format("%s -> Value: %s, Percentage: %s%n", nutrient, value, percentage));
		}

// 将所有拼接的内容转为字符串
		String finalResult = result.toString();
		return finalResult;
	}

	private static String extractPattern(String pattern, String text) {
		Pattern p = Pattern.compile(pattern);
		Matcher m = p.matcher(text);
		if (m.find()) {
			return m.group(1); // 返回正则匹配的第一个捕获组
		}
		return "";
	}
	private static String decodeUnicode(String str) {
		Pattern pattern = Pattern.compile("\\\\u([0-9A-Fa-f]{4})");
		Matcher matcher = pattern.matcher(str);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			char ch = (char) Integer.parseInt(matcher.group(1), 16);
			matcher.appendReplacement(sb, String.valueOf(ch));
		}
		matcher.appendTail(sb);
		return sb.toString();
	}
}
