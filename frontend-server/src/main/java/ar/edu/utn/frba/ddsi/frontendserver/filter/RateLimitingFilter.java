package ar.edu.utn.frba.ddsi.frontendserver.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  private Bucket createBucket() {
    // 100 requests por minuto por IP
    Bandwidth limit = Bandwidth.classic(100, Refill.greedy(100, Duration.ofMinutes(1)));
    return Bucket.builder().addLimit(limit).build();
  }

  private Bucket getBucket(String ip) {
    return buckets.computeIfAbsent(ip, k -> createBucket());
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain filterChain)
      throws ServletException, IOException {

    String method = request.getMethod();
    if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
      filterChain.doFilter(request, response);
      return;
    }

    String ip = request.getRemoteAddr();
    Bucket bucket = getBucket(ip);

    if (bucket.tryConsume(1)) {
      filterChain.doFilter(request, response);
    } else {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType("application/json");
      response.getWriter().write(
          "{\"error\": \"Too Many Requests\", \"message\": \"Has superado el límite de solicitudes. Intentá de nuevo en un minuto.\"}"
      );
    }
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return path.startsWith("/css/") || path.startsWith("/js/")
        || path.startsWith("/img/") || path.startsWith("/images/")
        || path.startsWith("/fotos/") || path.startsWith("/webjars/")
        || path.startsWith("/actuator/") || path.equals("/favicon.ico");
  }
}