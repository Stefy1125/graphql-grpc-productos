package com.stefhany.graphql_grpc_firebase.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import javax.annotation.PostConstruct;
import java.io.FileInputStream;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

  @PostConstruct
  public void init() {
    
    if (!FirebaseApp.getApps().isEmpty()) {
        System.out.println("[Firebase] Ya estaba inicializado");
        return;
    }

    try {
      // Intenta cargar desde resources; si no, desde raíz
      InputStream credStream = getClass().getClassLoader().getResourceAsStream("xxxx.json");
      if (credStream == null) {
        credStream = new FileInputStream("xxxx.json");
      }

      FirebaseOptions options = FirebaseOptions.builder()
          .setCredentials(GoogleCredentials.fromStream(credStream))
          .build();

      FirebaseApp.initializeApp(options);
    } catch (Exception e) {
      throw new IllegalStateException("No se pudo inicializar Firebase Admin. Verifica el service account JSON.", e);
    }
  }
}