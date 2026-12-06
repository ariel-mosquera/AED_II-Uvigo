package es.uvigo.esei.aed2.activity8;
/*-
 * #%L
 * AEDII - Activities
 * %%
 * Copyright (C) 2025 Rosalía Laza Fidalgo, María Reyes Pavón Rial,
 * Florentino Fernández Riverola, María Novo Lourés, and Miguel Reboiro Jato
 * %%
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import es.uvigo.esei.aed2.map.Map;
import es.uvigo.esei.aed2.map.HashMap;
import es.uvigo.esei.aed2.graph.Graph;
import es.uvigo.esei.aed2.graph.Vertex;
import es.uvigo.esei.aed2.graph.Edge;
import es.uvigo.esei.aed2.graph.AdjacencyList;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

public class GreedyAlgorithm {

    // Exercise 1
    public static <T> Graph<T, Integer> traveller(Graph<T, Integer> graph, Vertex<T> vertex) {
        Graph<T, Integer> solutionPath = new AdjacencyList<>();
        Set<Edge<T, Integer>> highways = graph.getEdges();
        Set<Vertex<T>> toVisit = graph.getVertices();
        Vertex<T> currentCity = vertex;
        boolean existsValidPath = true;

        solutionPath.addVertex(currentCity);
        toVisit.remove(currentCity);

        while (!toVisit.isEmpty() && existsValidPath) {
            Edge<T, Integer> shortestHighway = getShortestHighway(toVisit, currentCity, highways);

            if (shortestHighway == null) {
                existsValidPath = false;
            } else {
                Vertex<T> nearestCity = shortestHighway.getTarget();

                solutionPath.addVertex(nearestCity);
                solutionPath.addEdge(currentCity, nearestCity, shortestHighway.getLabel());

                currentCity = nearestCity;
                highways.remove(shortestHighway);
                toVisit.remove(currentCity);
            }
        }

        return toVisit.isEmpty() ? solutionPath : null;
    }

    private static <T> Edge<T, Integer> getShortestHighway(Set<Vertex<T>> toVisit, Vertex<T> startCity,
            Set<Edge<T, Integer>> highways) {
        Edge<T, Integer> shortest = null;

        for (Edge<T, Integer> current : highways) {
            if (current.getSource().equals(startCity) && toVisit.contains(current.getTarget())) {
                if (shortest == null || current.getLabel() < shortest.getLabel()) {
                    shortest = current;
                }
            }
        }

        return shortest;
    }

    // Exercise 2
    public static <T> Graph<T, Integer> prim(Graph<T, Integer> graph, Vertex<T> vertex) {
        Graph<T, Integer> solutionGraph = new AdjacencyList<>();
        Set<Edge<T, Integer>> edgesSet = graph.getEdges();
        Set<Vertex<T>> toVisit = graph.getVertices();
        boolean existsValidPath = true;

        toVisit.remove(vertex);

        while (!toVisit.isEmpty() && existsValidPath) {
            Edge<T, Integer> smallestEdge = getSmallestEdge(edgesSet, toVisit);

            if (smallestEdge == null) {
                existsValidPath = false;
            } else {
                Vertex<T> source = smallestEdge.getSource();
                toVisit.remove(smallestEdge.getTarget());
                edgesSet.remove(smallestEdge);

                solutionGraph.addVertex(source);
                solutionGraph.addVertex(smallestEdge.getTarget());
                solutionGraph.addEdge(source, smallestEdge.getTarget(), smallestEdge.getLabel());
            }
        }

        return toVisit.isEmpty() ? solutionGraph : null;
    }

    private static <T> Edge<T, Integer> getSmallestEdge(Set<Edge<T, Integer>> edgesSet, Set<Vertex<T>> toVisit) {
        Edge<T, Integer> smallestEdge = null;

        for (Edge<T, Integer> edge : edgesSet) {
            if (!toVisit.contains(edge.getSource()) && toVisit.contains(edge.getTarget())) {
                if (smallestEdge == null || edge.getLabel() < smallestEdge.getLabel()) {
                    smallestEdge = edge;
                }
            }
        }

        return smallestEdge;
    }

    // Exercise 3
    public static <T> Map<Vertex<T>, Integer> dijkstra(Graph<T, Integer> graph, Vertex<T> vertex) {
        final Integer INFINIT = Integer.MAX_VALUE;
        Set<Vertex<T>> toVisit = new HashSet<>();
        Map<Vertex<T>, Integer> distances = new HashMap<>();

        for (Vertex<T> current : graph.getVertices()) {
            toVisit.add(current);
            distances.add(current, INFINIT);
        }

        distances.add(vertex, 0);

        while (!toVisit.isEmpty()) {
            Vertex<T> vertexMin = minimum(distances, toVisit);
            Integer minDist = distances.get(vertexMin);
            toVisit.remove(vertexMin);

            for (Edge<T, Integer> edge : graph.getEdges()) {
                if (edge.getSource().equals(vertexMin) && toVisit.contains(edge.getTarget())) {
                    int distCurrEdge = edge.getLabel();

                    if ((distCurrEdge + minDist) < distances.get(edge.getTarget())) {
                        distances.add(edge.getTarget(), distCurrEdge + minDist);
                    }
                }
            }
        }

        return distances;
    }

    private static <T> Vertex<T> minimum(Map<Vertex<T>, Integer> distances, Set<Vertex<T>> toVisit) {
        Integer minDist = Integer.MAX_VALUE;
        Vertex<T> minimum = null;

        for (Vertex<T> curr : toVisit) {
            Integer currDist = distances.get(curr);
            if (currDist < minDist) {
                minDist = currDist;
                minimum = curr;
            }
        }

        return minimum;
    }

    // Exercise 4
    public static <T> Map<Vertex<T>, String> colourMap(Graph<T, Integer> graph, String[] colours) {
        Set<Vertex<T>> candidates = graph.getVertices();
        Map<Vertex<T>, String> solution = new HashMap<>();

        for (Vertex<T> vertex : candidates) {
            solution.add(vertex, chooseColour(graph, solution, colours, vertex));
        }

        return solution;
    }

    private static <T> String chooseColour(Graph<T, Integer> graph, Map<Vertex<T>, String> solution, String[] colours,
            Vertex<T> vertex) {
        /*
         * String colourChoosen = ""; boolean validColor = false; int pos = 0;
         * 
         * while (pos < colours.length && !validColor) { validColor = true;
         * colourChoosen = colours[pos++];
         * 
         * for (Vertex<T> adj : graph.getAdjacentsVertex(vertex)) { if
         * (solution.get(adj) != null && solution.get(adj).equals(colourChoosen)) {
         * validColor = false; break; } } }
         * 
         * return colourChoosen;
         */

        Set<String> adjColours = new HashSet<>();

        for (Vertex<T> adj : graph.getAdjacentsVertex(vertex)) {
            String adjColour = solution.get(adj);

            if (adjColour != null) {
                adjColours.add(adjColour);
            }
        }

        for (String colour : colours) {
            if (!adjColours.contains(colour)) {
                return colour;
            }
        }

        return "";
    }

    // Exercise 5
    public static Map<Integer, Integer> giveChange(int amountReturned, Map<Integer, Integer> changeAvailable) {

        return null;
    }

    // Exercise 6
    public static Set<String> burnCD(int maximumCapacity, Map<String, Integer> espacePrograms) {

        return null;
    }

    // Exercise 7
    public static Map<String, Integer> fillRucksack(int maxVolume, Map<String, Integer> amounts,
            Map<String, Integer> volumes) {
        Map<String, Integer> bag = new HashMap<>();
        boolean keepFilling = true;
        int occupiedVol = 0;

        while (occupiedVol < maxVolume && keepFilling) {
            int remainingSpace = maxVolume - occupiedVol;
            String itemToAdd = getLargestVolumeItem(amounts, volumes, remainingSpace);

            if (itemToAdd == null) {
                keepFilling = false;
            } else {
                int itemVol = volumes.get(itemToAdd);
                int amountToAdd = remainingSpace / itemVol;
                int totalAmount = amounts.get(itemToAdd);

                if (amountToAdd > totalAmount) {
                    amountToAdd = totalAmount;
                }

                bag.add(itemToAdd, amountToAdd);
                amounts.add(itemToAdd, totalAmount - amountToAdd);
                occupiedVol += amountToAdd * itemVol;
            }
        }

        return bag;
    }

    private static String getLargestVolumeItem(Map<String, Integer> amounts, Map<String, Integer> volumes,
            int remainingSpace) {
        String largest = null;
        int largestVol = 0;

        for (String currItem : amounts.getKeys()) {
            Integer currVol = volumes.get(currItem);
            Integer currAmount = amounts.get(currItem);

            if (currAmount > 0 && currVol > largestVol && currVol <= remainingSpace) {
                largest = currItem;
                largestVol = currVol;
            }
        }

        return largest;
    }

    // Exercise 8
    public static Map<Vertex<String>, String> examSchedule(Graph<String, Integer> graph, String[] daysWeek) {

        return null;
    }

    // Exercise 9
    public static Set<String> plannerActivities(List<Activity> listActivities) {
        Set<String> plan = new HashSet<>();
        int currentHour = 0;

        while (!listActivities.isEmpty()) {
            Activity selected = getBestActivity(listActivities, currentHour);
            listActivities.remove(selected);
            plan.add(selected.getNomActivity());

            List<Activity> discarded = new ArrayList<>();

            for (Activity activity : listActivities) {
                if (activity.getStart() < selected.getEnd()) {
                    discarded.add(activity);
                }
            }

            listActivities.removeAll(discarded);
        }

        return plan;
    }

    private static Activity getBestActivity(List<Activity> listActivities, int currentHour) {
        Activity selected = null;
        int finishEarlier = 25;

        for (Activity activity : listActivities) {
            if (activity.getEnd() < finishEarlier) {
                finishEarlier = activity.getEnd();
                selected = activity;
            }
        }

        return selected;
    }
}
