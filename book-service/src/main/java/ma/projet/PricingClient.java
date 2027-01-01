package ma.projet;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;
import io.github.resilience4j.retry.*;
import io.github.resilience4j.circuitbreaker.*;
import java.time.Duration;
import java.util.function.Supplier;
@Service public class PricingClient {
 private final RestTemplate rest;
 private final String base;
 private final Retry retry;
 private final CircuitBreaker breaker;
 public PricingClient(RestTemplateBuilder builder,@Value("${pricing.url:http://localhost:8082}") String base,RetryRegistry rr,CircuitBreakerRegistry cb){
  this.rest=builder.setConnectTimeout(Duration.ofSeconds(1)).setReadTimeout(Duration.ofSeconds(2)).build();
  this.base=base;this.retry=rr.retry("pricing");this.breaker=cb.circuitBreaker("pricing");
 }
 public double price(long id,boolean fail){
  Supplier<Double> request=()->rest.getForObject(base+"/api/prices/{id}?fail={fail}",Double.class,id,fail);
  try{return Retry.decorateSupplier(retry,CircuitBreaker.decorateSupplier(breaker,request)).get();}
  catch(RuntimeException e){return 0.0;}
 }
}