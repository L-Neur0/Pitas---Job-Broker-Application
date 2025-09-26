package ch.unisg.pitas.worker.robot.application.service;

import ch.unisg.ics.interactions.wot.td.ThingDescription;
import ch.unisg.ics.interactions.wot.td.io.TDGraphReader;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WorkerMirocardUriQueryService {

    private static final String ENTRY_POINT = "https://api.interactions.ics.unisg.ch/search/searchEngine";

    public static ThingDescription searchTD() {
        try {
            // Constructing SPARQL query
            String sparqlQuery = "@prefix td: <https://www.w3.org/2019/wot/td#>.\n" +
                    "@prefix miro: <https://interactions.ics.unisg.ch/mirogate#>.\n" +
                    "@prefix hmas: <https://purl.org/hmas/>.\n" +
                    "select ?thing\n" +
                    "where {\n" +
                    "  ?thing a td:Thing, miro:Mirogate .\n" +
                    "}";

            // Querying the SPARQL endpoint
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENTRY_POINT))
                    .header("Content-Type", "sparqlQuery")
                    .POST(HttpRequest.BodyPublishers.ofString(sparqlQuery))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.body());

            // Parsing the XML response to get the URI
            InputSource inStream = new InputSource();
            inStream.setCharacterStream(new StringReader(response.body()));
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(inStream);
            NodeList nodeList = document.getElementsByTagName("uri");

            if (nodeList.getLength() > 0) {
                String uri = nodeList.item(0).getTextContent();
                return getTD(uri); // Fetch Thing Description
            } else {
                throw new RuntimeException("No results found in the SPARQL response.");
            }

        } catch (Exception e) {
            throw new RuntimeException("Error during SPARQL query execution", e);
        }
    }

    public static ThingDescription getTD(String uri) {
        try {
            return TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, uri);
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving Thing Description from URI: " + uri, e);
        }
    }

}
