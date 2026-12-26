package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Dto.InstructorDto;
import com.example.demo.Dto.courseDto;
import com.example.demo.client.CourseClient;
import com.example.demo.client.InstructorClient;
import com.example.demo.dao.AssignmentRepository;
import com.example.demo.model.Assignment;

import feign.FeignException;

@CrossOrigin(origins = "*")
@RequestMapping("/assignments")
@RestController
public class AssignmentController {

	private final AssignmentRepository assignmentRepository;
	private final InstructorClient instructorClient;
	private final CourseClient courseClient;
	public AssignmentController(AssignmentRepository assignmentRepository, InstructorClient instructorClient,
			CourseClient courseClient) {
		
		this.assignmentRepository = assignmentRepository;
		this.instructorClient = instructorClient;
		this.courseClient = courseClient;
	}
	
@PostMapping
public ResponseEntity<?> save(@RequestBody Assignment assignment)
{
	  // Check Instructor
	int instructor=assignment.getInstructorId();
    try {

        InstructorDto instructorDto =  instructorClient.findInstructorById(instructor);

    } catch (FeignException.NotFound e) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Error : Instructor Id not found => "+instructor);
    }
    
    // Check Course
    int course=assignment.getCourseId();
    try {

        courseDto courseDto =courseClient.findCourseById(course);

    } catch (FeignException.NotFound e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error : Course Id not found => "+course);
    }
	
	assignment.setDueDate(LocalDate.now());
	Assignment assignment2= assignmentRepository.save(assignment);
	 return new ResponseEntity<>(assignment2,HttpStatus.CREATED);
}
@GetMapping
public ResponseEntity<List<Assignment>> findAllAssignment()
{
List<Assignment> list=assignmentRepository.findAll();
return ResponseEntity.ok(list);
}


@GetMapping("/{id}")
public ResponseEntity<?> findAssignmentById(@PathVariable("id") int id)
{
 Assignment assignment = assignmentRepository.findById(id).orElse(null);	
if(assignment==null)
{
return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body("Error : Assignment Id not found => "+id);

}
return ResponseEntity.ok(assignment);
}

@PutMapping("/{id}")
public ResponseEntity<?>  UpdateAssignment(@PathVariable("id")int id,@RequestBody Assignment assignment)
{
	if(assignmentRepository.existsById(id))
	{
	int instructor=assignment.getInstructorId();
    try {

        InstructorDto instructorDto =  instructorClient.findInstructorById(instructor);

    } catch (FeignException.NotFound e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error : Instructor Id not found => "+instructor);
    }
    
    // Check Course
    int course=assignment.getCourseId();
    try {

        courseDto courseDto =courseClient.findCourseById(course);

    } catch (FeignException.NotFound e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error : Course Id not found => "+course);
    }
	
	assignment.setId(id);
	Assignment assignment1 =assignmentRepository.save(assignment);	
return ResponseEntity.ok(assignment1);
	}
	else 
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
		        .body("Error : p Assignment Id not found => "+id);

	}
	
	}

@DeleteMapping("/{id}")
public ResponseEntity<Assignment>  DeleteAssignmentById(@PathVariable("id") int id)
{
	
if(assignmentRepository.existsById(id))
{
assignmentRepository.deleteById(id);
return ResponseEntity.noContent().build();
}
return ResponseEntity.notFound().build();

}
}


