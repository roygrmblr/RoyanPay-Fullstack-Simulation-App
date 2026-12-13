package id.royan.latihantugasakhir;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    @POST("api/login")
    Call<Models.LoginResponse> login(@Body Models.LoginRequest request);

    @GET("api/user")
    Call<Models.User> getUser(@Header("Authorization") String token);

    @POST("api/transfer")
    Call<Models.TransferResponse> transfer(
            @Header("Authorization") String token,
            @Body Models.TransferRequest request
    );

    @GET("api/history")
    Call<List<Models.Transaction>> getHistory(@Header("Authorization") String token);
}
