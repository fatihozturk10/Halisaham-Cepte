package com.halisaha.reservation.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    // Local Network IP (For deployment/testing on real devices over Wi-Fi)
    private static final String BASE_URL = "http://10.25.37.212:8080/";

    private static Retrofit publicRetrofit = null; // For Login/Register
    private static Retrofit authRetrofit = null; // For Profile, Reservation etc.

    public static ApiService getApiService(android.content.Context context) {
        // Authenticated Client
        if (authRetrofit == null) {
            okhttp3.OkHttpClient.Builder builder = new okhttp3.OkHttpClient.Builder();

            if (context != null) {
                final android.content.Context appContext = context.getApplicationContext();
                builder.addInterceptor(chain -> {
                    android.content.SharedPreferences prefs = appContext.getSharedPreferences("AppPrefs",
                            android.content.Context.MODE_PRIVATE);
                    String username = prefs.getString("username", null);
                    String password = prefs.getString("password", null);

                    if (username != null && password != null) {
                        String credentials = username + ":" + password;
                        String basic = "Basic " + android.util.Base64.encodeToString(credentials.getBytes(),
                                android.util.Base64.NO_WRAP);
                        okhttp3.Request request = chain.request().newBuilder()
                                .header("Authorization", basic)
                                .build();
                        return chain.proceed(request);
                    }
                    return chain.proceed(chain.request());
                });
            }

            authRetrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(builder.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return authRetrofit.create(ApiService.class);
    }

    // Public Client (Login/Register)
    public static ApiService getApiService() {
        if (publicRetrofit == null) {
            publicRetrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return publicRetrofit.create(ApiService.class);
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static String getImageUrl(String imagePath) {
        if (imagePath == null || imagePath.isEmpty())
            return null;
        if (imagePath.startsWith("http"))
            return imagePath;
        // Fix double slash issue if exists
        String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
        return BASE_URL + path;
    }
}
