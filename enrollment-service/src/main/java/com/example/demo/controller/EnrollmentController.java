package com.example.demo.controller;

import java.net.ResponseCache;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.client.CourseClient;
import com.example.demo.client.StudentClient;
import com.example.demo.dao.EnrollmentRepository;
import com.example.demo.dto.CourseDto;
import com.example.demo.dto.StudentDto;
import com.example.demo.model.Enrollment;

import feign.FeignException;

@CrossOrigin(origins = "*")
@RequestMapping("/enrollments")
@RestController
public class EnrollmentController {
private final EnrollmentRepository enrollmentRepository;
private final StudentClient studentClient;
private final CourseClient courseClient;

public EnrollmentController(EnrollmentRepository enrollmentRepository, StudentClient studentClient,
		CourseClient courseClient) {

	this.enrollmentRepository = enrollmentRepository;
	this.studentClient = studentClient;
	this.courseClient = courseClient;
}

@PostMapping
public ResponseEntity<?> addEnrollment(@RequestBody Enrollment enrollment){
	//check Student
	int student=enrollment.getStudentId();
	try {
			StudentDto studentDto=studentClient.findStudentById(student);
		
	}
	catch(FeignException.NotFound e) 
	{
		return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Error : Student Id not found => "+student);
	}
	//check Course
	int course=enrollment.getCourseId();
	try{
		CourseDto courseDto=courseClient.findCourseById(course);
	}
	catch(FeignException.NotFound e)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Error : CourseId not found => "+course);
	}
	
	enrollment.setEnrollmentDate(LocalDate.now());
	Enrollment enrollment1=enrollmentRepository.save(enrollment);
	return new ResponseEntity<>(enrollment1,HttpStatus.CREATED);
}
@GetMapping
public ResponseEntity<List<Enrollment>> findAll()
{
	List<Enrollment> list=enrollmentRepository.findAll();	
return ResponseEntity.ok(list);
}

@GetMapping("/{id}")
public ResponseEntity<Enrollment> findEnrollmentById(@PathVariable("id")int id)
{
	Enrollment enrollment=enrollmentRepository.findById(id).orElse(null);	
if(enrollment==null)
{
return ResponseEntity.notFound().build();
}
return ResponseEntity.ok(enrollment);
}


@PutMapping("/{id}")
public ResponseEntity<?> UpdateEnrollment(@PathVariable("id")int id,@RequestBody Enrollment enrollment)
{
	
	if(enrollmentRepository.existsById(id))
	{
	//check Student
		int student=enrollment.getStudentId();
		try {
			StudentDto studentDto=studentClient.findStudentById(student);
			
		}
		catch(FeignException.NotFound e) 
		{
			return ResponseEntity
	                .status(HttpStatus.NOT_FOUND)
	                .body("Error : Student Id not found => "+student);
		}
		//check Course
		int course=enrollment.getCourseId();
		try{
			CourseDto courseDto=courseClient.findCourseById(course);
		}
		catch(FeignException.NotFound e)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Error : CourseId not found => "+course);
		}
		enrollment.setId(id);
		enrollment.setEnrollmentDate(LocalDate.now());
	Enrollment enrollment1=enrollmentRepository.save(enrollment);	
	return ResponseEntity.ok(enrollment1);
	}
	else
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(" Error : enrollment Id not found => "+id);
	
	}
}

@DeleteMapping("/{id}")
public ResponseEntity<Enrollment>  DeleteById(@PathVariable("id")int id)
{
	if(enrollmentRepository.existsById(id))
	{

		enrollmentRepository.deleteById(id);	
		return	ResponseEntity.noContent().build();
}
return ResponseEntity.notFound().build();
}

}
