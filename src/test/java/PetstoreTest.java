import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetstoreTest {

        static long petId;
        static long orderId;
    static String username = "hermione";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://petstore.swagger.io/v2";

    }

    @Test
    @Order(1)
    public void cadastrarPet() throws InterruptedException {
        String petBody = "{\n" +
                "  \"name\": \"Bichento\",\n" +
                "  \"status\": \"available\"\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(petBody)
        .when()
                .post("/pet");

        response.then()
                .statusCode(200);

        System.out.println("Pet criado: " + response.getBody().asString());
        petId = response.jsonPath().getLong("id");
        Assertions.assertTrue(petId > 0, "petId deve ser maior que 0");
    }

    @Test
    @Order(2)
    public void cadastrarUsuario() throws InterruptedException {
        String userBody = "{\n" +
                "  \"id\": 0,\n" +
                "  \"username\": \"" + username + "\",\n" +
                "  \"firstName\": \"Hermione\",\n" +
                "  \"lastName\": \"Granger\",\n" +
                "  \"email\": \"hermione@hogwarts.com\",\n" +
                "  \"password\": \"123456\",\n" +
                "  \"phone\": \"999999999\",\n" +
                "  \"userStatus\": 1\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(userBody)
        .when()
                .post("/user");

        response.then().statusCode(200);
        System.out.println("Usuário criado: " + response.getBody().asString());
    }

    @Test
    @Order(3)
    public void venderPet() throws InterruptedException {
        String orderBody = "{\n" +
                "  \"petId\": " + petId + ",\n" +
                "  \"quantity\": 1,\n" +
                "  \"shipDate\": \"2025-09-27T12:00:00.000Z\",\n" +
                "  \"status\": \"placed\",\n" +
                "  \"complete\": true\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(orderBody)
        .when()
                .post("/store/order");

        response.then().statusCode(200);
        System.out.println("Pedido criado: " + response.getBody().asString());
        long respPetId = response.jsonPath().getLong("petId");
        Assertions.assertEquals(petId, respPetId, "petId no pedido deve corresponder ao pet criado");
        orderId = response.jsonPath().getLong("id");
    }

    @Test
    @Order(4)
    public void consultarPet() {
        Response response = given()
        .when()
                .get("/pet/" + petId);

        response.then().statusCode(200);
        System.out.println("Resposta consultarPet: " + response.getBody().asString());
        long foundId = response.jsonPath().getLong("id");
        Assertions.assertEquals(petId, foundId, "ID do pet consultado deve ser igual ao criado");
        Assertions.assertEquals("Bichento", response.jsonPath().getString("name"));
    }

    @Test
    @Order(5)
    public void consultarOrdem() {
        Response response = given()
        .when()
                .get("/store/order/" + orderId);

        response.then().statusCode(200);
        System.out.println("Resposta consultarOrdem: " + response.getBody().asString());
        long foundOrderId = response.jsonPath().getLong("id");
        long foundOrderPetId = response.jsonPath().getLong("petId");
        Assertions.assertEquals(orderId, foundOrderId, "ID do pedido consultado deve ser igual ao criado");
        Assertions.assertEquals(petId, foundOrderPetId, "petId no pedido consultado deve corresponder ao pet criado");
}
}