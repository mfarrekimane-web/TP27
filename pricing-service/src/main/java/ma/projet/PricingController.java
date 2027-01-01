package ma.projet;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.ThreadLocalRandom;
@RestController @RequestMapping("/api/prices")
public class PricingController {
 @GetMapping("/{bookId}") public double price(@PathVariable long bookId,@RequestParam(defaultValue="false") boolean fail){
  if(fail||ThreadLocalRandom.current().nextInt(100)<30)throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Prix indisponible");
  return 50.0+(bookId%10)*5;
 }
}