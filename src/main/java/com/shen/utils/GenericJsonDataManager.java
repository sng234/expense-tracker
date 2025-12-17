package com.shen.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.shen.implement.Identifiable;
import com.shen.implement.JsonConvert;
import jakarta.json.*;
import jakarta.json.stream.JsonGenerator;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import jakarta.json.JsonException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;

/**
 * @Author: Insight
 * @Description: TODO
 * @Date: 2025/12/15 10:56
 * @Version: 1.0
 */

public class GenericJsonDataManager <T extends Identifiable>{
    private  final JsonConvert<T> convert;

    private final  String dataFilePath;

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock(true);

    private JsonObject jsonRoot;

    private final Map<Integer,T> entityCache = new ConcurrentHashMap<>();

    private int currentMaxId = 0;

    //统计信息
    private final Map<String, Object> statistics = new ConcurrentHashMap<>();

    /**
     * 构造方法
     * @param convert 实体转换器
     * @param resourcePath 资源文件绝对路径
     */
    public GenericJsonDataManager(JsonConvert<T> convert,String resourcePath) throws IOException {
        this.convert = convert;
        this.dataFilePath = getWritableFilePath(resourcePath);
        loadData();
        initializeStatistics();

    }

    /**
     * 初始化统计信息
     */
    public  void initializeStatistics() {
        statistics.put("loadTime",LocalDate.now().toString());
        statistics.put("totalOperations", 0);
        statistics.put("addOperations", 0);
        statistics.put("deleteOperations", 0);
        statistics.put("updateOperations", 0);
    }

    /**
     * 加载数据
     */
    public void loadData() {
        lock.writeLock().lock();
        File file = new File(dataFilePath);
        try{
            InputStreamReader reader = new InputStreamReader(new FileInputStream(file),StandardCharsets.UTF_8);
            JsonReader jsonReader = Json.createReader(reader);
            jsonRoot = jsonReader.readObject();
            jsonReader.close();
            entityCache.clear();
            currentMaxId = 0;
            String entityType = convert.getEntityTypeName();
            if(jsonRoot.containsKey(entityType)){
                JsonArray entityArray = jsonRoot.getJsonArray(entityType);
                for(JsonValue value : entityArray){
                    JsonObject jsonObject = value.asJsonObject();
                    T entity = convert.fromJsonObject(jsonObject);
                    int id = entity.getId();
                    entityCache.put(id,entity);
                    if(id > currentMaxId){
                        currentMaxId = id;
                    }

                }
            }
        } catch (FileNotFoundException e) {
            // 文件不存在，创建一个新的空JSON文件
            createEmptyJsonFile(new File(dataFilePath));
            // 重新加载刚创建的空文件
            try {
                InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
                JsonReader jsonReader = Json.createReader(reader);
                jsonRoot = jsonReader.readObject();
                jsonReader.close();
            } catch (IOException ioException) {
                throw new RuntimeException("Failed to create or reload JSON file", ioException);
            }
        } catch (JsonException e) {
            // 处理空文件或损坏的文件
            System.err.println("Warning: JSON file is empty or corrupted, creating a new one");
            createEmptyJsonFile(new File(dataFilePath));
            // 重新加载刚创建的空文件
            try {
                InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
                JsonReader jsonReader = Json.createReader(reader);
                jsonRoot = jsonReader.readObject();
                jsonReader.close();
            } catch (IOException ioException) {
                throw new RuntimeException("Failed to create or reload JSON file", ioException);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     *
     * @param resourcePath 资源文件路径
     * @return 当文件不存在时，自动创建，否则直接返回
     * @throws IOException IO异常：父目录不存在；父目录不存在；父目录不存在； 磁盘满 / 只读等
     */
    public String getWritableFilePath(String resourcePath) throws IOException {
        File file = new File(resourcePath);
        String fileName = file.getName();
        String baseName = fileName.substring(0,fileName.lastIndexOf("."));
        String extension = fileName.substring(fileName.lastIndexOf("."));
        File parentDir  = file.getParentFile();
        File targetFile = null;
        // 先判断父目录是否存在
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        // 如果文件已经是 .json 文件且父目录存在或为 null，则直接使用原始文件
        if (extension.equalsIgnoreCase(".json")) {
            targetFile = file;
        } else {
            targetFile = new File(parentDir, baseName + ".json");
        }

        // 确保 fileTarget 不为 null
        if (targetFile != null && !targetFile.exists()) {
            createEmptyJsonFile(targetFile);
        }



        return targetFile.getAbsolutePath();
        }

    public void createEmptyJsonFile(File file) {
        lock.writeLock().lock();
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {

            JsonObject emptyJson = Json.createObjectBuilder()
                    .add(convert.getEntityTypeName(), Json.createArrayBuilder().build())
                    .add("metadata", Json.createObjectBuilder()
                            .add("version", "1.0")
                            .add("createdAt", System.currentTimeMillis())
                            .add("lastModified", System.currentTimeMillis())
                            .add("description", "Auto-generated JSON data file")
                            .build())
                    .build();

            JsonWriterFactory writerFactory = Json.createWriterFactory(
                    Collections.singletonMap(JsonGenerator.PRETTY_PRINTING, true));
            JsonWriter jsonWriter = writerFactory.createWriter(writer);
            jsonWriter.writeObject(emptyJson);

        } catch (IOException e) {
            throw new RuntimeException("Failed to create JSON file: " + file.getAbsolutePath(), e);
        } finally {
            lock.writeLock().unlock();
        }
    }


    /**
     * 保存数据
     */
    public  void saveData(){
        lock.writeLock().lock();
        try{
            JsonArrayBuilder entityArrayBuilder = Json.createArrayBuilder();
            for(T entity : entityCache.values()){
                entityArrayBuilder.add(convert.toJsonBuilder(entity));
            }
            //更新metadata
            JsonObjectBuilder metadataBuilder = jsonRoot.containsKey("metadata") ?  Json.createObjectBuilder(jsonRoot.getJsonObject("metadata")): Json.createObjectBuilder();

            metadataBuilder.add("lastModified",LocalDate.now().toString())
                    .add("totalRecords",entityCache.size())
                    .add("maxId",currentMaxId);
            JsonObjectBuilder rootBuilder  =  Json.createObjectBuilder();

            for(String key : jsonRoot.keySet()){
                if(!key.equals(convert.getEntityTypeName()) && !key.equals("metadata")){
                    rootBuilder.add(key,jsonRoot.get(key));
                }
            }
            rootBuilder.add(convert.getEntityTypeName(),entityArrayBuilder);
            rootBuilder.add("metadata",metadataBuilder);
            jsonRoot = rootBuilder.build();
            Map<String,Object> config = new HashMap<>();
            config.put(JsonGenerator.PRETTY_PRINTING,true);
            JsonWriterFactory writerFactory = Json.createWriterFactory(config);
            try (Writer writer = new OutputStreamWriter(
                    new FileOutputStream(dataFilePath), StandardCharsets.UTF_8)) {

                JsonWriter jsonWriter = writerFactory.createWriter(writer);
                jsonWriter.writeObject(jsonRoot);

            }
            updateStatistics();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to: " + dataFilePath, e);
        }
        finally {
            lock.writeLock().unlock();
        }
    }
    public  T add(T entity){
        lock.writeLock().lock();
        try {
            currentMaxId++;
            entity.setId(currentMaxId);
            entityCache.put(entity.getId(),entity);
            saveData();
            incrementOperationCount("add");
            return entity;
        }finally {
            lock.writeLock().unlock();
        }
    }
    public List<T> addAll(List<T>  entities){
        lock.writeLock().lock();
        try {
            List<T> addedEntities = new ArrayList<>();
            for(T entity: entities) {
                currentMaxId++;
                entity.setId(currentMaxId);
                entityCache.put(entity.getId(), entity);
                incrementOperationCount("add");
                addedEntities.add(entity);
            }
            if (!entities.isEmpty()){
                saveData();
            }
            return addedEntities;
        }finally {
            lock.writeLock().unlock();
        }

    }

    public boolean delete(Integer id) {
        lock.writeLock().lock();
        try {

            boolean removed = entityCache.remove(id) != null;
            if (removed) {
                saveData();
                incrementOperationCount("delete");
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int deleteIf(Predicate<T> condition) {
        lock.writeLock().lock();
        try {
            List<Integer> idsToRemove = new ArrayList<>();
            for (T entity : entityCache.values()) {
                if (condition.test(entity)) {
                    idsToRemove.add(entity.getId());
                }
            }

            for (Integer id : idsToRemove) {
                entityCache.remove(id);
            }

            if (!idsToRemove.isEmpty()) {
                saveData();
            }

            return idsToRemove.size();
        } finally {
            lock.writeLock().unlock();
        }
    }
    /**
     * 更新实体
     */
    public boolean update(T entity) {
        lock.writeLock().lock();
        try {
            if (entity.getId() == null || !entityCache.containsKey(entity.getId())) {
                return false;
            }

            entityCache.put(entity.getId(), entity);
            saveData();
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取所有实体
     */
    public List<T> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(entityCache.values());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 根据ID查找实体
     */
    public Optional<T> findById(Integer id) {
        lock.readLock().lock();
        try {
            return Optional.ofNullable(entityCache.get(id));
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 根据条件查找实体
     */
    public List<T> findByCondition(Predicate<T> condition) {
        lock.readLock().lock();
        try {
            List<T> result = new ArrayList<>();
            for (T entity : entityCache.values()) {
                if (condition.test(entity)) {
                    result.add(entity);
                }
            }
            return result;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取第一个满足条件的实体
     */
    public Optional<T> findFirst(Predicate<T> condition) {
        lock.readLock().lock();
        try {
            for (T entity : entityCache.values()) {
                if (condition.test(entity)) {
                    return Optional.of(entity);
                }
            }
            return Optional.empty();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取实体数量
     */
    public long count() {
        lock.readLock().lock();
        try {
            return entityCache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取满足条件的实体数量
     */
    public long count(Predicate<T> condition) {
        lock.readLock().lock();
        try {
            return entityCache.values().stream()
                    .filter(condition)
                    .count();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 是否存在满足条件的实体
     */
    public boolean exists(Predicate<T> condition) {
        lock.readLock().lock();
        try {
            for (T entity : entityCache.values()) {
                if (condition.test(entity)) {
                    return true;
                }
            }
            return false;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取下一个可用ID
     */
    public int getNextId() {
        lock.readLock().lock();
        try {
            return currentMaxId + 1;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 重新加载数据（从文件）
     */
    public void reload() {
        loadData();
    }

    /**
     * 备份数据到指定文件
     */
    public void backup(String backupPath) {
        lock.readLock().lock();
        try {
            File backupFile = new File(backupPath);
            File parentDir = backupFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (InputStream in = new FileInputStream(dataFilePath);
                 OutputStream out = new FileOutputStream(backupFile)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to backup data", e);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 从备份恢复数据
     */
    public void restore(String backupPath) {
        lock.writeLock().lock();
        try {
            File backupFile = new File(backupPath);
            if (!backupFile.exists()) {
                throw new FileNotFoundException("Backup file not found: " + backupPath);
            }

            try (InputStream in = new FileInputStream(backupFile);
                 OutputStream out = new FileOutputStream(dataFilePath)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

            // 重新加载数据
            loadData();

        } catch (IOException e) {
            throw new RuntimeException("Failed to restore data", e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取数据文件路径
     */
    public String getDataFilePath() {
        return dataFilePath;
    }
    /**
     * 获取统计信息
     */
    public Map<String, Object> getStatistics() {
        return new HashMap<>(statistics);
    }

    /**
     * 获取元数据
     */
    public JsonObject getMetadata() {
        lock.readLock().lock();
        try {
            return jsonRoot.containsKey("metadata")
                    ? jsonRoot.getJsonObject("metadata")
                    : Json.createObjectBuilder().build();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 将数据导出为CSV格式
     * @param csvFilePath CSV文件路径
     */
    public void exportToCsv(String csvFilePath) {
        lock.readLock().lock();
        try {
            // 检查文件路径格式
            if (csvFilePath == null || csvFilePath.trim().isEmpty()) {
                throw new IllegalArgumentException("CSV file path cannot be null or empty");
            }
            
            // 确保文件扩展名为.csv
            if (!csvFilePath.toLowerCase().endsWith(".csv")) {
                csvFilePath = csvFilePath + ".csv";
            }
            
            File csvFile = new File(csvFilePath);
            File parentDir = csvFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // 获取所有实体数据
            List<T> entities = new ArrayList<>(entityCache.values());
            if (entities.isEmpty()) {
                // 如果没有数据，创建带有标题行的空CSV文件
                createEmptyCsvWithHeaders(csvFilePath);
                return;
            }
            
            // 使用第一个实体确定字段结构
            T firstEntity = entities.get(0);
            JsonObjectBuilder builder = convert.toJsonBuilder(firstEntity);
            JsonObject jsonObject = builder.build();
            
            // 获取字段名
            Set<String> fieldNames = jsonObject.keySet();
            
            // 创建CSV schema
            CsvSchema.Builder schemaBuilder = CsvSchema.builder();
            for (String fieldName : fieldNames) {
                schemaBuilder.addColumn(fieldName);
            }
            CsvSchema schema = schemaBuilder.build().withHeader();
            
            // 准备数据
            List<Map<String, Object>> data = new ArrayList<>();
            for (T entity : entities) {
                JsonObjectBuilder entityBuilder = convert.toJsonBuilder(entity);
                JsonObject entityJson = entityBuilder.build();
                
                Map<String, Object> row = new LinkedHashMap<>();
                for (String fieldName : fieldNames) {
                    if (entityJson.containsKey(fieldName)) {
                        JsonValue value = entityJson.get(fieldName);
                        switch (value.getValueType()) {
                            case STRING:
                                row.put(fieldName, ((JsonString) value).getString());
                                break;
                            case NUMBER:
                                row.put(fieldName, ((JsonNumber) value).toString());
                                break;
                            case TRUE:
                                row.put(fieldName, true);
                                break;
                            case FALSE:
                                row.put(fieldName, false);
                                break;
                            default:
                                row.put(fieldName, value.toString());
                                break;
                        }
                    } else {
                        row.put(fieldName, "");
                    }
                }
                data.add(row);
            }
            
            // 写入CSV文件
            CsvMapper csvMapper = new CsvMapper();
            csvMapper.writer(schema).writeValues(new FileWriter(csvFile)).writeAll(data);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to export data to CSV: " + csvFilePath, e);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 创建带标题行的空CSV文件
     * @param csvFilePath CSV文件路径
     */
    private void createEmptyCsvWithHeaders(String csvFilePath) throws IOException {
        File csvFile = new File(csvFilePath);
        File parentDir = csvFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        
        // 如果没有数据，至少创建包含标题行的CSV文件
        try (FileWriter writer = new FileWriter(csvFile)) {
            // 不写入任何内容，创建空文件
        }
    }

    public void incrementOperationCount(String operationType){
        String key = operationType+"Operations";
        int count = (int)statistics.getOrDefault(key,0)+1;
        statistics.put(key,count);
        statistics.put("totalOperations", (int) statistics.getOrDefault("totalOperations", 0) + 1);
    }

    private void updateStatistics() {
        int totalOps = (int) statistics.getOrDefault("totalOperations", 0) + 1;
        statistics.put("totalOperations", totalOps);
        statistics.put("lastSaveTime", LocalDate.now().toString());
        statistics.put("recordCount", entityCache.size());
        statistics.put("maxId", currentMaxId);
    }
    




    


}
