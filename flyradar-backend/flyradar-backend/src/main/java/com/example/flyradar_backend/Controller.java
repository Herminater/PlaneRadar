package com.example.flyradar_backend;
import java.util.ArrayList;

import jakarta.annotation.PostConstruct;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class Controller {
    Radar R;

    @PostConstruct
	public void init(){
		System.out.println("Starter radar");
        R = new Radar();
	}

    @GetMapping("/api/planes") // kaldes fra frontend. Den opdaterer positionerne på flyene og retunerer så positionerne
    public ArrayList<Plane> getPlaneData() {
        R.updatePlanePos();
        return R.get_plane_pos();
    };

    @GetMapping("/api/shortestPath")
    public ArrayList<Plane> getShortestPath(){ // opdaterer og retunerer kotest path
        R.updatePlaneEdges();
        return R.getShortestPath(0,9);
    }

}