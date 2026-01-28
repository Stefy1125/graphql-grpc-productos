package com.stefhany.graphql_grpc_firebase.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class FirebaseAuthFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      String token = header.substring(7);
      try {
        FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(decoded.getUid(), null, List.of());
        auth.setDetails(decoded);
        SecurityContextHolder.getContext().setAuthentication(auth);
      } catch (FirebaseAuthException e) {
        // token inválido: seguimos sin autenticación; si quieres, puedes devolver 401 aquí
      }
    }
    filterChain.doFilter(request, response);
  }
}
