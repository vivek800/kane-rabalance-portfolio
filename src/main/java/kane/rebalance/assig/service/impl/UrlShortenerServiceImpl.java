package kane.rebalance.assig.service.impl;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import kane.rebalance.assig.config.Base62;
import kane.rebalance.assig.entity.UrlMapping;
import kane.rebalance.assig.repository.UrlRepository;
import kane.rebalance.assig.service.UrlShortenerService;

@Service
public class UrlShortenerServiceImpl implements UrlShortenerService{

	private static final String BASE_URL ="http://localhost:8080";
	
	
	private final UrlRepository urlRepository;
	
	public UrlShortenerServiceImpl(UrlRepository urlRepository)
	{
		this.urlRepository =urlRepository;
	}
	
	@Override
	@Transactional
	public String shortnerUrl(String url) {

	    if (url == null || url.isBlank()) {
	        throw new IllegalArgumentException("URL must not be null or empty");
	    }

	    UrlMapping mapping = new UrlMapping();
	    mapping.setLongUrl(url);

	   
	    UrlMapping saved = urlRepository.save(mapping);

	    String shortKey = Base62.encode(saved.getId());
	    saved.setShortKey(shortKey);

	     
	    return BASE_URL + "/" + shortKey;
	}


	@Override
	public String getOringinalUrl(String shortKey) {
		
		return urlRepository.findByShortKey(shortKey)
                .map(UrlMapping::getLongUrl)
                .orElseThrow(() -> new RuntimeException("URL not found"));
	}

}
