package com.example.tcccaio.retrofit

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitClient {
    // Age como um gerente que cuida para que exista apenas uma instância do Retrofit,
    // configurada corretamente e disponível para toda a aplicação
    companion object {
        // Dados compartilhados da classe
        private lateinit var INSTANCE: Retrofit
        private const val BASE_URL = "http://192.168.0.104:8080/"
        // Cria função que retorna uma instância do Retrofit
        private fun getRetrofitInstance(): Retrofit {
            // Prepara o cliente HTTP (OkHttp)
            val http = OkHttpClient.Builder()
            // Verifica se o Retrofit ja foi criado
            if (!Companion::INSTANCE.isInitialized) {
                // Se não existe, INICIA a construção do Retrofit
                INSTANCE = Retrofit.Builder()
                    // Configura o endereço da API
                    .baseUrl(BASE_URL)
                    // Define o cliente HTTP. É como contratar um motorista (OkHttp) para o
                    // seu aplicativo (Retrofit) chegar até o servidor
                    // Faz a conexão real com a internet
                    //️ Controla timeouts (tempo de espera)
                    // Lida com SSL/segurança
                    .client(http.build())
                    // Adiciona o conversor Gson para transformar JSON em objetos Kotlin
                    .addConverterFactory(GsonConverterFactory.create())
                    // Constrói a instância final do Retrofit
                    .build()
            }
            // Retorna o RetroFit
            return INSTANCE
        }

        // Método público que recebe uma interface de serviço e retorna uma implementação
        // gerada pelo Retrofit para fazer as chamadas de rede
        fun <ServiceRetrofit> createService(classService: Class<ServiceRetrofit>): ServiceRetrofit {
            return getRetrofitInstance().create(classService)
        }
    }
}