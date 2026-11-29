package com.nibm.mothercare;

import android.os.Build;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {

    private static final String EMULATOR_URL = "http://10.0.2.2:8080/";
    private static final String BASE_URL = "http://10.214.204.108:8080/";

    private static Retrofit retrofit;

    private RetrofitClient() {}

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu");
    }

    public static String getBaseUrl() {
        // Use emulator URL when running on an Android emulator, otherwise use the device URL.
        return isEmulator() ? EMULATOR_URL : BASE_URL;
    }

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        String path = original.url().encodedPath();
                        boolean isAuthEndpoint = path != null && path.startsWith("/api/auth/");

                        Request.Builder builder = original.newBuilder();
                        String token = SessionManager.getToken();
                        if (!isAuthEndpoint && token != null && !token.isEmpty()) {
                            builder.addHeader("Authorization", "Bearer " + token);
                        }

                        Response response = chain.proceed(builder.build());

                        // Clear invalid/expired session only on 401 from authenticated endpoints;
                        // network exceptions and 5xx errors never log the user out.
                        if (!isAuthEndpoint && response.code() == 401
                                && token != null && !token.isEmpty()) {
                            MyApplication.onUnauthorizedResponse();
                        }

                        return response;
                    })
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(getBaseUrl())
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static Retrofit getInstance() {
        return getRetrofitInstance();
    }

    public static ApiService getApiService() {
        return getRetrofitInstance().create(ApiService.class);
    }
}
