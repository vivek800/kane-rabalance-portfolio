package kane.rebalance.assig.service;

public interface UrlShortenerService {

	String shortnerUrl(String url);
	String getOringinalUrl(String shortKey);
}
