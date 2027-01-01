package ma.projet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service public class StockService {
 private final BookRepository repo;
 public StockService(BookRepository repo){this.repo=repo;}
 @Transactional public int borrow(long id){
  Book book=repo.findForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Livre introuvable"));
  if(book.stock<=0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock épuisé");
  book.stock--;
  return book.stock;
 }
}