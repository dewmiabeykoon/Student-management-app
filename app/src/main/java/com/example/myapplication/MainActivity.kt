package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Student
import com.example.myapplication.ui.components.StudentCard
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    // Database helper instance - manages SQLite database connection
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize the database helper
        // This creates/opens the database and ensures table exists
        dbHelper = DatabaseHelper(this)
        
        setContent {
            MyApplicationTheme {
                StudentManagementApp(dbHelper = dbHelper)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Close database connection when activity is destroyed
        dbHelper.close()
    }
}

/**
 * Main Composable for Student Management Application
 * Provides complete CRUD (Create, Read, Update, Delete) functionality
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentManagementApp(dbHelper: DatabaseHelper) {
    // State variables to hold input field values
    var studentId by remember { mutableStateOf("") }
    var studentName by remember { mutableStateOf("") }
    var studentEmail by remember { mutableStateOf("") }
    var studentPhone by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    
    // State to hold the list of students from database
    var students by remember { mutableStateOf(listOf<Student>()) }
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Load all students when screen loads
    LaunchedEffect(Unit) {
        students = dbHelper.getAllStudents()
    }
    
    // Refresh student list when search query changes
    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            students = dbHelper.getAllStudents()
        } else {
            students = dbHelper.searchStudentsByName(searchQuery)
        }
    }
    
    // UI Structure
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title
        Text(
            text = "Student Management System",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Input Fields Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Student Information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                
                // ID display field (read-only, auto-filled when selecting a student)
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { },
                    label = { Text("Student ID") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    readOnly = true,
                    placeholder = { Text("Auto-filled on selection") }
                )
                
                // Name input field
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter student name") }
                )
                
                // Email input field
                OutlinedTextField(
                    value = studentEmail,
                    onValueChange = { studentEmail = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter email address") }
                )
                
                // Phone input field
                OutlinedTextField(
                    value = studentPhone,
                    onValueChange = { studentPhone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter phone number") }
                )
            }
        }
        
        // Button Actions Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Add Student Button
            Button(
                onClick = {
                    if (studentName.isNotBlank() && studentEmail.isNotBlank() && studentPhone.isNotBlank()) {
                        val newStudent = Student(
                            name = studentName.trim(),
                            email = studentEmail.trim(),
                            phone = studentPhone.trim()
                        )
                        val rowId = dbHelper.insertStudent(newStudent)
                        if (rowId != -1L) {
                            Toast.makeText(context, "Student added successfully!", Toast.LENGTH_SHORT).show()
                            // Clear fields after adding
                            studentName = ""
                            studentEmail = ""
                            studentPhone = ""
                            // Refresh the list
                            students = dbHelper.getAllStudents()
                        } else {
                            Toast.makeText(context, "Failed to add student", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD")
            }
            
            // Update Student Button
            Button(
                onClick = {
                    if (studentId.isNotBlank() && studentName.isNotBlank() && studentEmail.isNotBlank() && studentPhone.isNotBlank()) {
                        val updatedStudent = Student(
                            id = studentId.toInt(),
                            name = studentName.trim(),
                            email = studentEmail.trim(),
                            phone = studentPhone.trim()
                        )
                        val rowsAffected = dbHelper.updateStudent(updatedStudent)
                        if (rowsAffected > 0) {
                            Toast.makeText(context, "Student updated successfully!", Toast.LENGTH_SHORT).show()
                            // Clear fields after updating
                            studentId = ""
                            studentName = ""
                            studentEmail = ""
                            studentPhone = ""
                            // Refresh the list
                            students = dbHelper.getAllStudents()
                        } else {
                            Toast.makeText(context, "Failed to update student", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Please select a student to update", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("UPDATE")
            }
        }
        
        // Second row of buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Delete Student Button
            Button(
                onClick = {
                    if (studentId.isNotBlank()) {
                        val rowsAffected = dbHelper.deleteStudent(studentId.toInt())
                        if (rowsAffected > 0) {
                            Toast.makeText(context, "Student deleted successfully!", Toast.LENGTH_SHORT).show()
                            // Clear fields after deleting
                            studentId = ""
                            studentName = ""
                            studentEmail = ""
                            studentPhone = ""
                            // Refresh the list
                            students = dbHelper.getAllStudents()
                        } else {
                            Toast.makeText(context, "Failed to delete student", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Please select a student to delete", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("DELETE")
            }
            
            // Clear All Button
            Button(
                onClick = {
                    val rowsDeleted = dbHelper.deleteAllStudents()
                    Toast.makeText(context, "$rowsDeleted students deleted", Toast.LENGTH_SHORT).show()
                    // Clear fields
                    studentId = ""
                    studentName = ""
                    studentEmail = ""
                    studentPhone = ""
                    // Refresh the list
                    students = dbHelper.getAllStudents()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("CLEAR ALL")
            }
        }
        
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search by Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            placeholder = { Text("Type to search...") },
            singleLine = true
        )
        
        // Student List Display Section
        Text(
            text = "Student List (${students.size})",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        
        // LazyColumn to display all students (efficient for large lists)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (students.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No students in database\nClick ADD to create a new record",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentCard(
                            student = student,
                            onClick = {
                                // Load selected student data into input fields
                                studentId = student.id.toString()
                                studentName = student.name
                                studentEmail = student.email
                                studentPhone = student.phone
                                Toast.makeText(context, "Selected: ${student.name}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }
}