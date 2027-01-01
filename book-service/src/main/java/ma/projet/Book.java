package ma.projet;
import jakarta.persistence.*;
@Entity
public class Book {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String title;
 @Column(nullable=false) public String author;
 @Column(nullable=false) public int stock;
}