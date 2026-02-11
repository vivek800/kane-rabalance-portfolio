package kane.rebalance.assig.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Table(name = "url_mapping")
@Data
@Entity
public class UrlMapping {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	    @Column(unique = true)
	    private String shortKey;

	    @Column(nullable = false, length = 2000)
	    private String longUrl;

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getShortKey() {
			return shortKey;
		}

		public void setShortKey(String shortKey) {
			this.shortKey = shortKey;
		}

		public String getLongUrl() {
			return longUrl;
		}

		public void setLongUrl(String longUrl) {
			this.longUrl = longUrl;
		}


}
