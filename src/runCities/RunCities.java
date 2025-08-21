package runCities;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.*;

public class RunCities {

	public static void main(String[] args) {
		
		//Initialize Graph
		Graph cityGraph = new Graph();
		
		//Arguments from command line
		String cityFile = args[0];
		String roadFile = args[1];
		String algorithm  =args[2];
		String citySource = args[3];
		String cityDestination = args[4];
		
		//populate data from Cities.txt and Roads.txt files
		populateData(cityGraph, cityFile, roadFile, cityDestination);
		
		//Algorithm switch case
		switch(algorithm)
		{
			case "UCS":	uniformCostSearch(cityGraph, citySource, cityDestination);
						break;
			case "A*" :	AStarSearch(cityGraph, citySource, cityDestination);
						break;
			case "RBFS":RBFS(cityGraph, citySource, cityDestination);
						break;
		}
		
	}
	
	//INPUT : 
	//	cityGraph : City Graph
	// cityFileName : City Data Filename
	//	roadFileName : Road Data Filename
	//	cityDestination : Destination City
	//OUTPUT: Importing cities and road data from the files, evaluating and storing heuristic values
	public static void populateData(Graph cityGraph, String cityFileName, String roadFileName, String cityDestination)
	{
		try
		{			
			Float destinationX = 0f;
			Float destinationY = 0f;
			
			File citiesFile = new File("./" + cityFileName);
			Scanner cityScanner = new Scanner(citiesFile);
			
			//Import city data
			while (cityScanner.hasNextLine()) 
			{
		        String data = cityScanner.nextLine();
		        String[] city = data.split(",");
		        if(city.length==3)
		        {
		        	Float x = Float.parseFloat(city[1]);
		        	Float y = Float.parseFloat(city[2]);
		        	cityGraph.pushCityMap(city[0], x, y);
		        	if(cityDestination.equals(city[0]))
		        	{
		        		destinationX = x;
		        		destinationY = y;
		        	}
		        }
		     }
			cityScanner.close();
			
			//Evaluate Heuristic values of each city
			for(String cityData : cityGraph.getCityList())
			{
				Float heuristicValue = (float) Math.sqrt(Math.pow(cityGraph.getCityData(cityData).getCoord().x - destinationX, 2) + Math.pow(cityGraph.getCityData(cityData).getCoord().y - destinationY, 2));
				cityGraph.getCityData(cityData).setHeuristicValue(heuristicValue);
			}
			
			File roadFile = new File("./" + roadFileName);
			Scanner roadScanner = new Scanner(roadFile);
			
			//Import road data
			while (roadScanner.hasNextLine()) {
		        String data = roadScanner.nextLine();
		        String[] road = data.split(",");
		        if(road.length==3)
		        {
		        	Float distance = Float.parseFloat(road[2].replaceAll(" ", ""));
		        	String source = road[0].replaceAll(" ", "");
		        	String destination = road[1].replaceAll(" ", "");
		        	cityGraph.pushRoadMap(source, destination, distance);
		        }
		      }
			roadScanner.close();
		}
		catch(Exception ex)
		{
			System.out.println("An error occurred.");
		    ex.printStackTrace();
		}
	}
	
	//INPUT:
	//	cityGraph : City Graph
	//	citySource : Source/Start City
	//	cityDestination : Destination/Goal City
	//OUTPUT: Search for an optimal path from source to destination using Uniform Cost Search Algorithm
	public static void uniformCostSearch(Graph cityGraph, String citySource, String cityDestination)
	{
		try
		{
			System.out.println("------------------UCS---------------------\n");
			List<String> visitedCity = new ArrayList();
			Map<String, String> pathMap = new HashMap();
			Float totalDistance = 0f;
			
			PriorityQueue<CityNode> cityQueue = new PriorityQueue();
			cityQueue.add(new CityNode(citySource, 0f));
			
			Boolean flag = false;
			
			Map<String, Float> cityCostMap = new HashMap();
			cityCostMap.put(citySource, (float)0);
			pathMap.put(citySource, null);
			
			//While priority queue is not empty -> while there are still cities to explore
			while(cityQueue.size()>0)
			{
				CityNode city = cityQueue.remove();
				System.out.print("Current Node(City) : " + city.getCity() + "\n");
				
				//If we reach the goal, then take the total distance, mark the goal as visited city and break the loop
				if(city.getCity().equals(cityDestination))
				{
					flag = true;
					totalDistance = city.getCost();
					visitedCity.add(city.getCity());
					System.out.println("\n---------------------------------\n");
					System.out.println("GOAL STATE REACHED! : " + city.getCity());
					break;
				}
				
				printCurrentPath(cityQueue);
				
				//If the city hasn't been explored already, explore it's successors/neighbors
				if(!visitedCity.contains(city.getCity()))
				{
					List<Edge> neighborList = cityGraph.getCityData(city.getCity()).getPathMap();
					System.out.println("Number of neighbors of " + city.getCity() + " : " + neighborList.size());
					for(int i=0;i<neighborList.size();i++)
					{
						Float updatedDistance = city.getCost() + neighborList.get(i).getDistance();
						System.out.println("Check neighbor : " + neighborList.get(i).getCity() + "  Distance : " + updatedDistance);
						
						//If the city hasn't already been explored or if the city has been explored and if the current distance is less than the previously stored distance
						if(!cityCostMap.containsKey(neighborList.get(i).getCity()) || (cityCostMap.containsKey(neighborList.get(i).getCity()) && updatedDistance < cityCostMap.get(neighborList.get(i).getCity())))
						{
							//Add the city in the queue and update it's parent path and the distance
							cityQueue.add(new CityNode(neighborList.get(i).getCity(), updatedDistance));
							cityCostMap.put(neighborList.get(i).getCity(), updatedDistance);
							pathMap.put(neighborList.get(i).getCity(), city.getCity());
						}
					}
				}
				
				//Add the city to visited/explored city list
				visitedCity.add(city.getCity());
				printVisitedCities(visitedCity);
				printActualPath(pathMap, city.getCity());
			}
			
			//Result : If path was found or not -> If yes, then print distance and the actual path.
			if(flag==true)
			{
				System.out.println("Total Distance : " + totalDistance);
				System.out.println("****Actual Path from Start state " + citySource + " to Goal state " + cityDestination + "****");
				printActualPath(pathMap, cityDestination);
			}
			else
			{
				System.out.println("Goal Not Found");
			}
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	cityGraph : City Graph
	//	citySource : Source/Start City
	//	cityDestination : Destination/Goal City
	//OUTPUT: Search for an optimal path from source to destination using A* Algorithm
	public static void AStarSearch(Graph cityGraph, String citySource, String cityDestination)
	{
		try
		{
			System.out.println("----------------A-Star-------------------\n");
			List<String> visitedCity = new ArrayList();
			Map<String, String> pathMap = new HashMap();
			Float totalDistance = 0f;
			String actualPath = "";
			
			//Unexplored Cities Queue
			PriorityQueue<CityNode> OPEN = new PriorityQueue();
			OPEN.add(new CityNode(citySource,  citySource, cityGraph.getCityHeuristicValue(citySource), 0f));
			
			//Explored Cities Queue
			PriorityQueue<CityNode> CLOSED = new PriorityQueue();			
			
			Boolean flag = false;
			
			pathMap.put(citySource, null);
			
			//While OPEN priority queue is not empty -> while there are still cities to explore
			while(OPEN.size()>0)
			{
				CityNode city = OPEN.remove();
				System.out.print("Current Node(City) : " + city.getCity() + "\n");
				
				//If we reach the goal, then take the total distance, mark the goal as visited city, take the actual path and break the loop
				if(city.getCity().equals(cityDestination))
				{
					flag = true;
					totalDistance = city.getCost();
					visitedCity.add(city.getCity());
					System.out.println("\n------------------------------------------\n");
					System.out.println("GOAL STATE REACHED! : " + city.getCity());
					actualPath = city.getRoad();
					break;
				}
				
				printCurrentPath(OPEN);
				
				//Add the city in explored queue
				CLOSED.add(city);
				
				//Explore the city's successors/neighbors
				List<Edge> successorList = cityGraph.getCityData(city.getCity()).getPathMap();
				System.out.println("Number of neighbors of " + city.getCity() + " : " + successorList.size());
				for(int i=0;i<successorList.size();i++)
				{
					//g(n) -> actual distance from the start city to successorList.get(i) city
					Float gValue = city.getCost() + successorList.get(i).getDistance();
					//h(n) -> estimated distance from successorList.get(i) city to the destination/goal city
					Float hValue = cityGraph.getCityHeuristicValue(successorList.get(i).getCity());
					
					//fValue = g(n) + h(n)
					Float fValue = gValue + hValue;
					
					String pathMapToSuccessor = "";
					
					//if the successor city is parent of the ancestor node(parent of the 'city' node) - this case comes up when the graph is bidirectional
					//if the successor city is present in either OPEN or CLOSED queue and the value is greater than that present in the queue
					if(successorList.get(i).getCity().equals(pathMap.get(city.getCity())) || isAvailableInQueue(OPEN, successorList.get(i).getCity(), pathMapToSuccessor, fValue) || isAvailableInQueue(CLOSED, successorList.get(i).getCity(), pathMapToSuccessor, fValue))
					{
						continue;
					}

					String pathMapToNode = getPathToSuccessor(pathMap, city.getCity());
					pathMapToSuccessor = pathMapToNode + "-" + successorList.get(i).getCity();
					
					System.out.println("Check neighbor : " + successorList.get(i).getCity() + "  F-value : " + fValue);
					System.out.println("PathMapToSuccessor : " + pathMapToSuccessor);
					
					//Add successor city in the OPEN queue and update it's parent city
					OPEN.add(new CityNode(successorList.get(i).getCity(), pathMapToSuccessor, fValue, gValue));
					pathMap.put(successorList.get(i).getCity(), city.getCity());
				}
				
				//Add city in the visited city list
				visitedCity.add(city.getCity());
				System.out.println("\nOPEN QUEUE");
				printVisitedCitiesInAStar(OPEN);
				System.out.println("\nTraversed Cities(CLOSED QUEUE)");
				printVisitedCitiesInAStar(CLOSED);
				//printActualPath(pathMap, city.getCity());
				System.out.println("\n------------------------------------------\n");
			}
			
			//Result : If path was found or not -> If yes, then print distance and the actual path.
			if(flag==true)
			{
				System.out.println("Total Distance : " + totalDistance);
				System.out.println("****Actual Path from Start state " + citySource + " to Goal state " + cityDestination + "****");
				System.out.println("Actual Path : " + actualPath);
			}
			else
			{
				System.out.println("Goal Not Found");
			}
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	cityGraph : City Graph
	//	citySource : Source/Start City
	//	cityDestination : Destination/Goal City
	//OUTPUT: Search for an optimal path from source to destination using RBFS Algorithm
	public static void RBFS(Graph cityGraph, String citySource, String cityDestination)
	{
		try
		{
			System.out.println("------------------RBFS---------------------");
			Map<String, String> pathMap =new HashMap();
			pathMap.put(citySource, null);
			
			CityNode solution = RBFSUtil(cityGraph, new CityNode(citySource, citySource, cityGraph.getCityHeuristicValue(citySource), 0f), Float.POSITIVE_INFINITY, cityDestination, pathMap);
			
			System.out.println("OUTPUT:");
			if(solution.isResult())
			{
				System.out.println("Actual Path : " + getPathToSuccessor(pathMap, cityDestination));
			}
			else
			{
				System.out.println("No path found to the goal");
			}
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	cityGraph : City Graph
	//	node : Current Node/City
	//	fLimit : fValue
	//	cityDestination : Destination/Goal City
	//	pathMap : child-parent mapping data
	//OUTPUT: Utility function for search for an optimal path from source to destination using RBFS Algorithm
	public static CityNode RBFSUtil(Graph cityGraph, CityNode node, Float fLimit, String cityDestination, Map<String, String> pathMap)
	{
		try
		{
			//If the node is the destination city then set solution as success/true and return the node
			if(node.getCity().equals(cityDestination))
			{
				node.setResult(true);
				return node;
			}
			
			System.out.println("------------------STATE--------------------");
			System.out.println("Current Node : " + node.getCity() + " fValue : " + node.getfValue());
			PriorityQueue<CityNode> successorQueue = new PriorityQueue();
			
			//If the city does not have any successors
			if(node.getCity().equals("INF") && cityGraph.getCityData(node.getCity())==null)
			{
				node.setResult(false);
				return node;
			}
			
			//Explore the successor cities and add in the priority queue with their fValue
			for(Edge road : cityGraph.getCityData(node.getCity()).getPathMap())
			{
				//g(n) -> actual distance from the start city to successorList.get(i) city
				Float gValue = node.getCost() + road.getDistance();
				//h(n) -> estimated distance from successorList.get(i) city to the destination/goal city
				Float hValue = cityGraph.getCityHeuristicValue(road.getCity());
				
				//fValue = g(n) + h(n)
				Float fValue = gValue + hValue;
				
				//Add parent of the successor city and set the path for it
				pathMap.put(road.getCity(), node.getCity());
				node.setRoad(getPathToSuccessor(pathMap, cityDestination));	

				//Enqueue in the priority queue
				successorQueue.add(new CityNode(road.getCity(), node.getCity() + "-" + road.getCity(), Math.max(fValue, node.getfValue()), road.getDistance()));
				
				System.out.println("Successor Node : " + road.getCity() + ", Max fValue : " + Math.max(fValue, node.getfValue()));
			}
			successorQueue.add(new CityNode("INF", "INF", Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY));
			
			//If no successor, then return the failure solution with infinity fValue
			if(successorQueue.size()==0)
			{
				node.setResult(false);
				node.setfValue(Float.POSITIVE_INFINITY);
				return node;
			}
			
			printCurrentPath(successorQueue);
			
			while(true)
			{
				//Find the best node(min fValue)
				CityNode bestNode = successorQueue.remove();
				System.out.println("Best Node : " + bestNode.getCity());
				System.out.println("Path Till Node " + bestNode.getCity() + " : " + getPathToSuccessor(pathMap, bestNode.getCity()));
				System.out.println("-------------------------------------------");
				
				//If best node's fValue is bigger than the passed fLimit, then return failure and the larger fValue
				if(bestNode.getfValue()>fLimit)
				{
					bestNode.result = false;
					return bestNode;
				}
				
				//Get the second best fValue and store it to send the min of this or fLimit value
				CityNode alternativeNode = successorQueue.size()==1 ? successorQueue.remove() : null;
				Float minFValue = alternativeNode == null ? fLimit : Math.min(fLimit, alternativeNode.getfValue());
				
				//Return result(success/failure) from the other levels based on the minimum fLimit value
				CityNode result = RBFSUtil(cityGraph, bestNode, minFValue, cityDestination, pathMap);
				bestNode.setResult(result.isResult());
				bestNode.setfValue(result.getfValue());
				
				if(result.isResult())
				{
					return bestNode;
				}
				
				//If we received the result as false and the fValue is IMFINITY, then we can assume the subtree cannot be explored more
				if(!result.isResult() && result.getfValue()==Float.POSITIVE_INFINITY)
				{
					return result;
				}
				
				successorQueue.add(bestNode);
			}
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
		return null;
	}
	
	//INPUT:
	//	cityQueue : OPEN/CLOSED Cities QUeue
	//	successorPath : Path from start city to successor city
	//	city : Successor City
	// fValue : g(city) + h(city) 
	//OUTPUT: Checks if the city is present in the queue, if yes then checks if current fValue is greater than the previously stored fValue 
	public static boolean isAvailableInQueue(PriorityQueue<CityNode> cityQueue, String city, String successorPath, Float fValue)
	{
		try
		{
			CityNode[] queue = cityQueue.toArray(new CityNode[cityQueue.size()]);
			for(CityNode node : queue)
			{
				if(node.getCity().equals(city) && node.getfValue()<fValue)
				{
					return true;
				}
			}
			return false;
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
		return true;
	}
	
	//INPUT:
	//	cityQueue : City Priority Queue
	//OUTPUT: Prints current cities present in the queue
	public static void printCurrentPath(PriorityQueue<CityNode> cityQueue)
	{
		try
		{
			if(cityQueue.size()==0)
			{
				System.out.println("Current Priority Queue -> Empty");
				return;
			}
			
			System.out.print("Current Priority Queue -> ");
			CityNode[] queue = cityQueue.toArray(new CityNode[cityQueue.size()]);
			String currentPath = "[";
			for(CityNode node : queue)
			{
				currentPath += "(" + node.getCity() + "," + node.getCost() + ")";
			}
			currentPath += "]";
			System.out.println(currentPath);
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	pathMap : child-parent mapping data
	//	cityDestination : Destination/Goal City
	//OUTPUT: Returns path from start city to current successor city
	public static String getPathToSuccessor(Map<String, String> pathMap, String cityDestination)
	{
		try
		{
			List<String> path = new ArrayList<>();
	        for(String city = cityDestination; city != null; city = pathMap.get(city)) {
	            path.add(city);
	        }
	        Collections.reverse(path);  
	        return String.join("-", path);
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
		return null;
	}
	
	//INPUT:
	//	visitedCities : Already explored cities
	//OUTPUT: prints the already explored cities
	public static void printVisitedCities(List<String> visitedCities)
	{
		try
		{
			System.out.println("Traversed Cities");
			String currentVistedCities = "";
			for(int i=0;i<visitedCities.size()-1;i++)
			{
				currentVistedCities += visitedCities.get(i) + ",";
			}
			currentVistedCities += visitedCities.get(visitedCities.size()-1);
			System.out.println(currentVistedCities);
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	CLOSED : Explored Queue
	//OUTPUT: Prints already explored cities in A* search algorithm
	public static void printVisitedCitiesInAStar(PriorityQueue<CityNode> CLOSED)
	{
		try
		{
			CityNode[] queue = CLOSED.toArray(new CityNode[CLOSED.size()]);
			StringBuilder currentPath = new StringBuilder("[");
			for(CityNode node : queue)
			{
				currentPath.append("(" + node.getCity() + "," + node.getCost() + ")");
			}
			currentPath.append("]");
			System.out.println(currentPath);
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
	
	//INPUT:
	//	pathMap : child-parent mapping data
	//	cityDestination : Destination/Goal City
	//OUTPUT: Prints the optimal path resulting from different search algorithms
	public static void printActualPath(Map<String, String> pathMap, String cityDestination)
	{
		try
		{
			List<String> path = new ArrayList<>();

	        for(String city = cityDestination; city != null; city = pathMap.get(city)) {
	            path.add(city);
	        }
	        Collections.reverse(path);  
	        System.out.println("Current Path to State " + cityDestination + " : " + String.join(" -> ", path));
	        System.out.println("\n---------------------------------\n");
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
	}
}


//CityNode Class -> Used as data type for Priority Queues
class CityNode implements Comparable<CityNode>
{
	String city;
	String road;
	Float cost;
	Float fValue;
	boolean result = false;
	CityNode()
	{
		this.result = false;
	}
	CityNode(String city, Float cost)
	{
		this.city = city;
		this.cost = cost;
		this.result = false;
	}
	CityNode(String city, String road, Float cost)
	{
		this.city = city;
		this.road = road;
		this.cost = cost;
		this.result = false;
	}
	CityNode(String city, String road, Float fValue, Float cost)
	{
		this.city = city;
		this.road = road;
		this.cost = cost;
		this.fValue = fValue;
		this.result = false;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public Float getCost() {
		return cost;
	}
	public void setCost(Float cost) {
		this.cost = cost;
	}
	public String getRoad() {
		return road;
	}
	public void setRoad(String road) {
		this.road = road;
	}
	public Float getfValue() {
		return fValue;
	}
	public void setfValue(Float fValue) {
		this.fValue = fValue;
	}
	public boolean isResult() {
		return result;
	}
	public void setResult(boolean result) {
		this.result = result;
	}
	@Override
	public int compareTo(CityNode o) {
		return Float.compare(this.cost, o.cost);
	}
}
