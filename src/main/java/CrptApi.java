import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Создание документа для ввода в оборот товара, произведенного в РФ
 * @author Roman Rataev
 */
public class CrptApi {
    private static final String URL = "https://markirovka.demo.crpt.tech";
    private final long period;
    private final Semaphore semaphore;

    /**
     * Конструктор
     * @param timeUnit промежуток времени, ограничивающий количество запросов за него
     * @param requestLimit максимальное количество запросов в промежутке времени
     */
    public CrptApi(TimeUnit timeUnit, int requestLimit) {
        this.period = timeUnit.toMillis(1);
        this.semaphore = new Semaphore(requestLimit);
    }

    /**
     * Создание документа для ввода в оборот товара, произведенного в РФ
     * @param document документ для ввода в оборот товара, произведенного в РФ
     * @param signature подпись
     */
    private synchronized Response sendRusProductDocumentTradeTurnoverRequest(RusProductDocument document, String signature) throws InterruptedException {
        semaphore.acquire();
        String documentFormat = "MANUAL";
        String type = "LP_INTRODUCE_GOODS";
        String bearerToken = "testBearerToken";
        String additionalUrl = "/api/v3/lk/documents/commissioning/contract/create";

        try {
            ObjectMapper mapper = new ObjectMapper();
            Request rq = new Request(document, documentFormat, "", type, signature);
            String body = mapper.writeValueAsString(rq);

            URL obj = new URL(URL + additionalUrl);
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();

            con.setRequestMethod("POST");
            con.setRequestProperty("content-Type", "application/json");
            con.setRequestProperty("Authorization", "Bearer " + bearerToken);
            con.setDoOutput(true);

            OutputStreamWriter writer = new OutputStreamWriter(con.getOutputStream(), StandardCharsets.UTF_8);
            writer.write(body);
            writer.flush();

            int httpCode = con.getResponseCode();
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder responseString = new StringBuilder();
            while ((in.readLine()) != null) {
                responseString.append(in.readLine());
            }
            in.close();

            Response response;
            if (httpCode == 200)
                response = mapper.readValue(responseString.toString(), SuccessResponse.class);
            else
                response = mapper.readValue(responseString.toString(), ErrorResponse.class);

            System.out.println("Полученный ответ: \n" + response.toString());
            return response;
        }
        catch (JsonProcessingException ex) {
            System.out.println("Ошибка при обработке присланного документа");
            ex.printStackTrace();
        }
        catch (IOException ex) {
            System.out.println("Ошибка при отправке запроса");
            ex.printStackTrace();
        }
        finally {
            Thread.sleep(period);
            semaphore.release();
        }
        return null;
    }

    /**
     * Продукт, произведенный в РФ
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private class RusProductDocument {
        @JsonProperty("description")
        Description description;
        @JsonProperty("doc_id")
        String docId;
        @JsonProperty("doc_status")
        String docStatus;
        @JsonProperty("doc_type")
        String docType;
        @JsonProperty("importRequest")
        String importRequest;
        @JsonProperty("owner_inn")
        String ownerInn;
        @JsonProperty("participant_inn")
        String participantInn;
        @JsonProperty("producer_inn")
        String producerInn;
        @JsonProperty("production_date")
        String productionDate;
        @JsonProperty("production_type")
        String productionType;
        @JsonProperty("products")
        List<Product> products;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        @JsonProperty("reg_date")
        Date regDate;
        @JsonProperty("reg_number")
        String regNumber;

        /**
         * Конструктор
         * @param description описание
         * @param docId Идентификатор
         * @param docStatus Статус документа
         * @param docType Тип документа
         * @param importRequest
         * @param ownerInn ИНН собственника товара
         * @param participantInn ИНН участника оборота товаров
         * @param producerInn ИНН производителя товара
         * @param productionDate Дата производства товара
         * @param productionType Тип производственного заказа
         * @param products Перечень товаров
         * @param regDate Дата и время регистрации
         * @param regNumber Регистрационный номер документа
         */
        public RusProductDocument(Description description, String docId, String docStatus, String docType, String importRequest, String ownerInn,
                          String participantInn, String producerInn, String productionDate, String productionType, List<Product> products,
                          Date regDate, String regNumber) {
            this.description = description;
            this.docId = docId;
            this.docStatus = docStatus;
            this.docType = docType;
            this.importRequest = importRequest;
            this.ownerInn = ownerInn;
            this.participantInn = participantInn;
            this.producerInn = producerInn;
            this.productionDate = productionDate;
            this.productionType = productionType;
            this.products = products;
            this.regDate = regDate;
            this.regNumber = regNumber;
        }

        public RusProductDocument() {}

        public Description getDescription() {
            return description;
        }

        public String getDocId() {
            return docId;
        }

        public String getDocStatus() {
            return docStatus;
        }

        public String getDocType() {
            return docType;
        }

        public String getImportRequest() {
            return importRequest;
        }

        public String getOwnerInn() {
            return ownerInn;
        }

        public String getParticipantInn() {
            return participantInn;
        }

        public String getProducerInn() {
            return producerInn;
        }

        public String getProductionDate() {
            return productionDate;
        }

        public String getProductionType() {
            return productionType;
        }

        public List<Product> getProducts() {
            return products;
        }

        public Date getRegDate() {
            return regDate;
        }

        public String getRegNumber() {
            return regNumber;
        }

        public void setDescription(Description description) {
            this.description = description;
        }

        public void setDocId(String docId) {
            this.docId = docId;
        }

        public void setDocStatus(String docStatus) {
            this.docStatus = docStatus;
        }

        public void setDocType(String docType) {
            this.docType = docType;
        }

        public void setImportRequest(String importRequest) {
            this.importRequest = importRequest;
        }

        public void setOwnerInn(String ownerInn) {
            this.ownerInn = ownerInn;
        }

        public void setParticipantInn(String participantInn) {
            this.participantInn = participantInn;
        }

        public void setProducerInn(String producerInn) {
            this.producerInn = producerInn;
        }

        public void setProductionDate(String productionDate) {
            this.productionDate = productionDate;
        }

        public void setProductionType(String productionType) {
            this.productionType = productionType;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }

        public void setRegDate(Date regDate) {
            this.regDate = regDate;
        }

        public void setRegNumber(String regNumber) {
            this.regNumber = regNumber;
        }
    }

    /**
     * Продукт
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private class Product {
        @JsonProperty("certificate_document")
        String certificateDocument;
        @JsonProperty("certificate_document_date")
        String certificateDocumentDate;
        @JsonProperty("certificate_document_number")
        String certificateDocumentNumber;
        @JsonProperty("owner_inn")
        String ownerInn;
        @JsonProperty("producer_inn")
        String producerInn;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        @JsonProperty("production_date")
        Date productionDate;
        @JsonProperty("tnved_code")
        String tnvedCode;
        @JsonProperty("uit_code")
        String uitCode;
        @JsonProperty("uitu_code")
        String uituCode;

        /**
         * Конструктор
         * @param certificateDocument Код вида документа обязательной сертификации
         * @param certificateDocumentDate Дата документа обязательной сертификации
         * @param certificateDocumentNumber Номер документа обязательной сертификации
         * @param ownerInn ИНН собственника
         * @param producerInn ИНН производителя товара
         * @param productionDate Дата производства товара из общих сведениях о вводе товаров в оборот
         * @param tnvedCode Код товарной номенклатуры (10 знаков)
         * @param uitCode Уникальный идентификатор товара
         * @param uituCode Уникальный идентификатор транспортной упаковки
         */
        public Product(String certificateDocument, String certificateDocumentDate, String certificateDocumentNumber, String ownerInn, String producerInn, Date productionDate, String tnvedCode, String uitCode, String uituCode) {
            this.certificateDocument = certificateDocument;
            this.certificateDocumentDate = certificateDocumentDate;
            this.certificateDocumentNumber = certificateDocumentNumber;
            this.ownerInn = ownerInn;
            this.producerInn = producerInn;
            this.productionDate = productionDate;
            this.tnvedCode = tnvedCode;
            this.uitCode = uitCode;
            this.uituCode = uituCode;
        }

        public Product() {}

        public String getCertificateDocument() {
            return certificateDocument;
        }

        public String getCertificateDocumentDate() {
            return certificateDocumentDate;
        }

        public String getCertificateDocumentNumber() {
            return certificateDocumentNumber;
        }

        public String getOwnerInn() {
            return ownerInn;
        }

        public String getProducerInn() {
            return producerInn;
        }

        public Date getProductionDate() {
            return productionDate;
        }

        public String getTnvedCode() {
            return tnvedCode;
        }

        public String getUitCode() {
            return uitCode;
        }

        public String getUituCode() {
            return uituCode;
        }

        public void setCertificateDocument(String certificateDocument) {
            this.certificateDocument = certificateDocument;
        }

        public void setCertificateDocumentDate(String certificateDocumentDate) {
            this.certificateDocumentDate = certificateDocumentDate;
        }

        public void setCertificateDocumentNumber(String certificateDocumentNumber) {
            this.certificateDocumentNumber = certificateDocumentNumber;
        }

        public void setOwnerInn(String ownerInn) {
            this.ownerInn = ownerInn;
        }

        public void setProducerInn(String producerInn) {
            this.producerInn = producerInn;
        }

        public void setProductionDate(Date productionDate) {
            this.productionDate = productionDate;
        }

        public void setTnvedCode(String tnvedCode) {
            this.tnvedCode = tnvedCode;
        }

        public void setUitCode(String uitCode) {
            this.uitCode = uitCode;
        }

        public void setUituCode(String uituCode) {
            this.uituCode = uituCode;
        }
    }

    /**
     * Описание
     */
    private class Description {
        @JsonProperty("participantInn")
        String participantInn;

        /**
         * Конструктор
         * @param participantInn ИНН Участника оборота товаров
         */
        public Description(String participantInn) {
            this.participantInn = participantInn;
        }

        public Description() {}
    }

    /**
     * Запрос
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private class Request {
        @JsonProperty("product_document")
        RusProductDocument productDocument;
        @JsonProperty("document_format")
        String documentFormat;
        @JsonProperty("product_group")
        String productGroup;
        @JsonProperty("type")
        String type;
        @JsonProperty("signature")
        String signature;

        /**
         * Конструктор
         * @param productDocument документ продукта
         * @param documentFormat формат документа
         * @param productGroup товарная группа
         * @param type тип документа
         * @param signature подпись
         */
        public Request(RusProductDocument productDocument, String documentFormat, String productGroup, String type, String signature) {
            this.productDocument = productDocument;
            this.documentFormat = documentFormat;
            this.productGroup = productGroup;
            this.type = type;
            this.signature = signature;
        }

        public Request() {}

        public RusProductDocument getProductDocument() {
            return productDocument;
        }

        public void setProductDocument(RusProductDocument productDocument) {
            this.productDocument = productDocument;
        }

        public String getDocumentFormat() {
            return documentFormat;
        }

        public void setDocumentFormat(String documentFormat) {
            this.documentFormat = documentFormat;
        }

        public String getProductGroup() {
            return productGroup;
        }

        public void setProductGroup(String productGroup) {
            this.productGroup = productGroup;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }
    }

    /**
     * Ответ
     */
    private abstract class Response {
    }

    /**
     * Успешный ответ
     */
    private class SuccessResponse extends Response {
        @JsonProperty("value")
        String value;

        /**
         * Конструктор
         * @param value Уникальный идентификатор документа в ИС МП
         */
        public SuccessResponse(String value) {
            this.value = value;
        }

        public SuccessResponse() {}

        @Override
        public String toString() {
            return "SuccessResponse{" +
                    "value='" + value + '\'' +
                    '}';
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    /**
     * Ответ с ошибкой
     */
    private class ErrorResponse extends Response {
        @JsonProperty("code")
        String code;
        @JsonProperty("error_message")
        String errorMessage;
        @JsonProperty("description")
        String description;

        /**
         * Конструктор
         * @param code Код ошибки
         * @param errorMessage Сообщение об ошибке
         * @param description Описание ошибки
         */
        public ErrorResponse(String code, String errorMessage, String description) {
            this.code = code;
            this.errorMessage = errorMessage;
            this.description = description;
        }

        public ErrorResponse() {}

        @Override
        public String toString() {
            return "ErrorResponse{" +
                    "code='" + code + '\'' +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", description='" + description + '\'' +
                    '}';
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
