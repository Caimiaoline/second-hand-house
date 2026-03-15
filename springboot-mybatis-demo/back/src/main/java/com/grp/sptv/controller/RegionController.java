
package com.grp.sptv.controller;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.grp.sptv.model.Predict;
import com.grp.sptv.model.PredictParm;
import com.grp.sptv.service.RegionService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")  // 基础路径
public class RegionController {

    @Autowired
    private RegionService regionService;  // 引入 RegionService

    @Value("${python.compiler.path}")
    private String pythonCompilerPath;

    @Value("${api.url}")
    private  String API_URL ;

    @Value("${api.key}")
    private  String API_KEY ;
    // 获取所有省份和地区
    @GetMapping("/regions")
    public List<Map<String, String>> getRegions() {
        return regionService.getAllRegions();  // 调用服务层方法获取省份和地区数据
    }

    // 根据省份获取该省份下的所有地区
    @GetMapping("/regions/{province}")
    public List<String> getCitiesByProvince(@PathVariable("province") String province) {
        return regionService.getCitiesByProvince(province);  // 获取指定省份的地区
    }

    @PostMapping("/predict-price")
    public String predict(@RequestBody PredictParm predictParm) throws IOException, InterruptedException {
        String csvFilePath = "../../scikit_learn/new_preparation/start.csv";
        String pythonFile = "../../api_for_tud/deepseek_new.py";
        String position = predictParm.getProvince() + predictParm.getCity() + predictParm.getSpecificAddress();
        // 清理无效的Unicode字符
        position = position.replaceAll("[\\ud800-\\udfff]", "");
        ProcessBuilder pb = new ProcessBuilder(pythonCompilerPath, pythonFile);
        pb.redirectErrorStream(true); // 合并错误流
        Process process = pb.start();

        // 确保完整写入
        try (OutputStream outputStream = process.getOutputStream()) {
            outputStream.write((position + "\n").getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        }

        // 等待进程结束并读取全部输出
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
        String line = reader.readLine();

        // 将获取的经纬度输入到predictparm中，并保存在csv
        String[] coordinates = line.split("_");
        String regex = "[+-]?\\d+(\\.\\d+)?";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(coordinates[0]);
        if (matcher.find()) {
            String floatStr = matcher.group();
            predictParm.setLongitude(floatStr);
        }
        matcher = pattern.matcher(coordinates[1]);
        if (matcher.find()) {
            String floatStr = matcher.group();
            predictParm.setLatitude(floatStr);
        }
        writePredictParmToCsv(predictParm, csvFilePath);
        //System.out.println(System.getProperty("user.dir"));
        // 运行预处理和预测脚本
        String batOutput = runBatFile("../../scikit_learn/new_preparation/new.bat");
        System.out.println("BAT Output: " + batOutput);
        //System.out.println(System.getProperty("user.dir"));
        // 读取结果返回
        return "1";
    }
    @PostMapping("/predict")
    public String predict(@RequestBody Predict predict)throws IOException, InterruptedException{
        String csvFile;
        if (Objects.equals(predict.getMoudle(), "machine")){
            String batOutput = runBatFile("../../scikit_learn/new_preparation/machine.bat");
            System.out.println("BAT Output: " + batOutput);
            csvFile = "../../scikit_learn/new_preparation/output.csv";
        }
        else {
            String batOutput = runBatFile("../../scikit_learn/new_preparation/deep.bat");
            System.out.println("BAT Output: " + batOutput);
            csvFile = "../../scikit_learn/new_preparation/predicted_results.csv";
        }
        //System.out.println(System.getProperty("user.dir"));
        // 读取结果返回
        String linecsv;
        String csvSplitBy = ",";
        List<String> predictedPriceData = new ArrayList<>();
        int targetColumnIndex = -1;
        String result = null;

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            // 读取表头
            if ((linecsv = br.readLine()) != null) {
                String[] headers = linecsv.split(csvSplitBy);
                for (int i = 0; i < headers.length; i++) {
                    if ("predicted_price_per_sqm".equals(headers[i])) {
                        targetColumnIndex = i;
                        break;
                    }
                }
            }
            // 读取后续数据行
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(csvSplitBy);
                if (targetColumnIndex < values.length) {
                    predictedPriceData.add(values[targetColumnIndex]);
                }
            }

            // 打印结果
            double pricePer = Double.parseDouble(predictedPriceData.get(0));
            double area = Double.parseDouble(predict.getArea());
            double price = pricePer * area;
            result = String.format("%.2f", price);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/ai_predict")
    public String predictPriceWithAI(@RequestBody PredictParm predictParm) {
        String totalprice = null;
        try {
            // 构建请求内容
            String content = "请预测下列数据的每平米房价（万元），需要精确到小数点后4位，只输出最后预测到的结果" +
                    "数据:" + predictParm.toString();
            // 调用API
            String result = callAPI(content,predictParm.getAi_type());
            // 输出结果
            double pricePer = Double.parseDouble(result);
            double area = Double.parseDouble(predictParm.getArea());
            double price = pricePer * area;
            totalprice = String.format("%.2f", price);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return totalprice;
    }
    private String callAPI(String content,String ai_type) throws IOException {
        // 构建请求体
        String requestBody = "{\"messages\":[{\"role\":\"system\",\"content\":\"严格按照用户要求的输出格式给出答案，并且一定是完整答案，不要任何的省略，精度也要精准保留\"}," +
                "{\"role\":\"user\",\"content\":\"" + content + "\"}],\"model\":\"" + ai_type + "\",\"temperature\":0.1}";

        // 创建HTTP连接
        URL url = new URL(API_URL + "/chat/completions");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
        connection.setDoOutput(true);

        // 发送请求
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 读取响应
        try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            System.out.println(response.toString());
            // 解析JSON响应并提取content字段
            JSONObject jsonResponse = new JSONObject(response.toString());
            JSONArray choices = jsonResponse.getJSONArray("choices");
            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.getJSONObject("message");
            String content1 = message.getString("content");

            // 使用正则表达式提取最后的数字
//            int startIndex = content.indexOf("<think>");
//            int endIndex = content.indexOf("</think>");
//            if (startIndex != -1 && endIndex != -1) {
//                content1 = content.substring(0, startIndex) + content.substring(endIndex + "</think>".length());
//            }
//            System.out.println(content1);
            return content1;
        } finally {
            connection.disconnect();
        }
    }
    private void writePredictParmToCsv(PredictParm predictParm, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write CSV header
            writer.append("price,position,time,province,district,hux,area,towards,fitment,floor,year,type1,type2,longitude,latitude\n");

            // Write data
            writer.append(predictParm.getPrice()).append(",");
            writer.append(predictParm.getSpecificAddress()).append(","); // position
            writer.append("2024-02-27 00:00:00").append(","); // time
            writer.append(predictParm.getProvince()).append(","); // province
            writer.append(predictParm.getCity()).append(","); // district
            writer.append(predictParm.getRoom()).append("室").append(predictParm.getHall()).append("厅").append(","); // hux
            writer.append(predictParm.getArea()).append(","); // area
            writer.append(predictParm.getTowards()).append(","); // towards
            writer.append(predictParm.getFitment()).append(","); // fitment
            writer.append(predictParm.getFloor_type()).append(","); // floor
            writer.append("2012年").append(","); // year
            writer.append(predictParm.getType1()).append(","); // type1
            writer.append(predictParm.getType2()).append(","); // type2
            writer.append(predictParm.getLongitude()).append(","); // longitude
            writer.append(predictParm.getLatitude()).append("\n"); // latitude

            System.out.println("CSV file created successfully at: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error writing to CSV file: " + e.getMessage());
        }
    }

    private String runBatFile(String batFilePath) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(batFilePath);
        processBuilder.redirectErrorStream(true); // 合并错误流
        Process process = processBuilder.start();

        // 读取输出流
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        // 等待进程结束
        int exitCode = process.waitFor();
        output.append("Exit Code: ").append(exitCode).append("\n");

        return output.toString();
    }
}
