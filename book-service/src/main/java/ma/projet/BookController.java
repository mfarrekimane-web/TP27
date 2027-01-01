package ma.projet;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController @RequestMapping("/api/books")
public class BookController {
 private final BookRepository repo; private final StockService stock; private final PricingClient pricing;
 public BookController(BookRepository repo,StockService stock,PricingClient pricing){this.repo=repo;this.stock=stock;this.pricing=pricing;}
 @GetMapping public List<Book> all(){return repo.findAll();}
 @GetMapping("/{id}") public Book get(@PathVariable long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Book create(@RequestBody Book b){
  if(b.title==null||b.title.isBlank()||b.author==null||b.author.isBlank()||b.stock<0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Livre invalide");
  b.id=null;return repo.save(b);
 }
 public record BorrowResult(long bookId,int stockLeft,double price,String instance){}
 @PostMapping("/{id}/borrow") public BorrowResult borrow(@PathVariable long id,@RequestParam(defaultValue="false") boolean fail){
  int left=stock.borrow(id);
  return new BorrowResult(id,left,pricing.price(id,fail),System.getenv().getOrDefault("INSTANCE_ID","local"));
 }
}