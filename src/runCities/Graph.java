package runCities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Graph {
	HashMap<String, City> cityMap;
	public Graph()
	{
		cityMap = new HashMap();
	}
	public Graph(HashMap<String, City> cityMap) {
		this.cityMap = cityMap;
	}
	public HashMap<String, City> getCityMap() {
		return cityMap;
	}
	public void pushCityMap(String city, Float x, Float y)
	{
		Coordinates coord = new Coordinates(x, y);
		City data = new City(coord);
		cityMap.put(city, data);
	}
	public void pushRoadMap(String source, String destination, Float weight)
	{	
		cityMap.get(source).pushPathMap(destination, weight);
	}
	public City getCityData(String city)
	{
		return cityMap.get(city);
	}
	public List<String> getCityList()
	{
		return new ArrayList<String>(this.cityMap.keySet());
	}
	public Float getCityHeuristicValue(String city)
	{
		return cityMap.get(city).getHeuristicValue();
	}
	
}
class City {
	private Coordinates coord;
	private Float heuristicValue;
	private List<Edge> pathMap;
	public City()
	{
		coord = new Coordinates();
		this.pathMap = new ArrayList<Edge>();
		this.heuristicValue = (float) 0;
	}
	public City(Coordinates city)
	{
		this.coord = city;
		this.pathMap = new ArrayList<Edge>();
		this.heuristicValue = (float) 0;
	}
	public City(Coordinates city, List<Edge> pathMap) {
		this.coord = city;
		this.pathMap = pathMap;
		this.heuristicValue = (float) 0;
	}
	public Coordinates getCoord() {
		return coord;
	}
	public List<Edge> getPathMap() {
		return pathMap;
	}
	public void pushPathMap(String destination, Float weight)
	{
		Edge path = new Edge(destination, weight);
		this.pathMap.add(path);
	}
	public Float getHeuristicValue() {
		return heuristicValue;
	}
	public void setHeuristicValue(Float heuristicValue) {
		this.heuristicValue = heuristicValue;
	}
	
}

class Coordinates {
	Float x;
	Float y;
	Coordinates()
	{
		
	}
	Coordinates(Float x, Float y)
	{
		this.x=x;
		this.y=y;
	}
}

class Edge {
	String city;
	Float distance;
	Edge()
	{
		
	}
	Edge(String city, Float distance)
	{
		this.city = city;
		this.distance = distance;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public Float getDistance() {
		return distance;
	}
	public void setDistance(Float distance) {
		this.distance = distance;
	}
}


