package com.ilogic.microservices.auth.service.externalorder.dhl;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import com.ilogic.microservices.auth.service.externalorder.dhl.model.EventCreateAndPublishMultipleCM2;

public class XmlProcessor {

	private Jaxb2Marshaller marshaller;
	
	public XmlProcessor() {
		Jaxb2Marshaller jaxb2Marshaller = new Jaxb2Marshaller();
		jaxb2Marshaller.setContextPath("com.ilogic.microservices.auth.service.externalorder.dhl.model");
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("jaxb.formatted.output", true);
		jaxb2Marshaller.setMarshallerProperties(map);
		
		this.marshaller = jaxb2Marshaller;
	}
	
	// Converts Object to XML file
	public void objectToXML(String fileName, Object graph) {
		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(fileName);
			marshaller.marshal(graph, new StreamResult(fos));
		} catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			try {
				fos.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	// Converts Object to XML String
	public String objectToXmlString(Object graph) {
		StringWriter buf = new StringWriter();
		try {
			marshaller.marshal(graph, new StreamResult(buf));
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return buf.toString();
	}

	// Converts XML to Java Object
	private Object xmlToObject(String fileName) {
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(fileName);
			return marshaller.unmarshal(new StreamSource(fis));
		} catch(Exception ex) {
			ex.printStackTrace();
		} 
		finally {
			try {
				fis.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;
	}
	
	public EventCreateAndPublishMultipleCM2 readDhlEntity(String path) {
		EventCreateAndPublishMultipleCM2 ret = null;
		try {
			ret = (EventCreateAndPublishMultipleCM2) this.xmlToObject(path);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return ret;
	}

	public static String find(String content, String path) {
		String ret = null;
		try {
			DocumentBuilder dBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			InputStream in = new ByteArrayInputStream(content.getBytes("UTF-8"));
			Document document = dBuilder.parse(in);
			XPath xPath = XPathFactory.newInstance().newXPath();
			
//			String xpathStr = "//eventCreateAndPublishMultipleCM2/EvtMsg/*";
			NodeList nodeList = (NodeList) xPath.evaluate(path, document, XPathConstants.NODESET);
			ret = nodeListToString(nodeList);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return ret;
	}
	
	private static String nodeListToString(NodeList nodes) throws TransformerException {
	    StringWriter buf = new StringWriter();
	    Transformer xform = TransformerFactory.newInstance().newTransformer();
	    xform.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
	    for(int i=0; i<nodes.getLength(); i++) {
	    	xform.transform(new DOMSource(nodes.item(i)), new StreamResult(buf));
	    }
	    return (buf.toString());
	}
}
