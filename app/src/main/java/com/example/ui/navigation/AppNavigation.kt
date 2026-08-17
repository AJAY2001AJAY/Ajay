package com.example.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.AppViewModel
import com.example.ui.patient.PatientHome
import com.example.ui.patient.PatientCases
import com.example.ui.patient.PatientCaseDetail
import com.example.ui.patient.PatientDoctorProfile
import com.example.ui.patient.PatientChat
import com.example.ui.patient.CallScreen
import com.example.ui.doctor.DoctorHome
import com.example.ui.admin.AdminHome
import com.example.ui.admin.AdminVerification
import com.example.ui.admin.AdminVerifyDoc
import com.example.ui.LoginScreen
import com.example.ui.LandingScreen
import com.example.ui.PatientRegistration
import com.example.ui.DoctorRegistration
import com.example.ui.DoctorApplicationSubmitted

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var splashFinished by remember { mutableStateOf(false) }

    Crossfade(
        targetState = splashFinished,
        animationSpec = tween(500),
        label = "SplashCrossfade"
    ) { isFinished ->
        if (!isFinished) {
            com.example.ui.SplashScreen(onTimeout = { splashFinished = true })
        } else {
            NavHost(
                navController = navController,
                startDestination = if (currentUser == null) "landing" else getHomeRoute(currentUser?.role),
                modifier = modifier
            ) {
        composable("landing") {
            LandingScreen(navController)
        }
        
        composable("patient_registration") {
            PatientRegistration(viewModel, navController)
        }
        
        composable("doctor_registration") {
            DoctorRegistration(viewModel, navController)
        }
        
        composable("doctor_application_submitted") {
            DoctorApplicationSubmitted(navController)
        }
        
                composable("patient_payment/{doctorId}") { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            com.example.ui.patient.PatientConsultationPayment(doctorId, viewModel, navController)
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = { role ->
                    navController.navigate(getHomeRoute(role)) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }

        // Patient Routes
        composable("patient_home") { PatientHome(viewModel, navController) }
        composable("patient_prescription/{prescriptionId}") {
            val prescriptionId = it.arguments?.getString("prescriptionId") ?: return@composable
            com.example.ui.patient.PatientPrescriptionView(prescriptionId, viewModel, navController)
        }
        composable("patient_cases") { PatientCases(viewModel, navController) }
        composable("patient_case_detail/{caseId}") { backStackEntry -> 
            val caseId = backStackEntry.arguments?.getString("caseId") ?: return@composable
            PatientCaseDetail(caseId, viewModel, navController) 
        }
        composable("patient_doctor/{doctorId}") { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: return@composable
            PatientDoctorProfile(doctorId, viewModel, navController)
        }
        composable("chat/{peerId}") { backStackEntry ->
            val peerId = backStackEntry.arguments?.getString("peerId") ?: return@composable
            PatientChat(peerId, viewModel, navController)
        }
        composable("call/{peerId}") { backStackEntry ->
            val peerId = backStackEntry.arguments?.getString("peerId") ?: return@composable
            CallScreen(peerId, viewModel, navController)
        }
        
        // Doctor Routes
        composable("doctor_home") { DoctorHome(viewModel, navController) }
        composable("doctor_create_prescription/{patientId}") {
            val patientId = it.arguments?.getString("patientId") ?: return@composable
            com.example.ui.doctor.DoctorCreatePrescription(patientId, viewModel, navController)
        }
        composable("doctor_patient/{patientId}") {
            val patientId = it.arguments?.getString("patientId") ?: return@composable
            com.example.ui.doctor.DoctorPatientCaseFile(patientId, viewModel, navController)
        }

        // Admin Routes
        composable("admin_home") {
            if (currentUser?.role != "SUPER_ADMIN") {
                Text("Access denied.", modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center))
                return@composable
            }
            AdminHome(viewModel, navController) 
        }
                composable("admin_payments") {
            com.example.ui.admin.AdminPayments(viewModel, navController)
        }
        composable("admin_verification") {
            if (currentUser?.role != "SUPER_ADMIN") {
                Text("Access denied.", modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center))
                return@composable
            }
            AdminVerification(viewModel, navController) 
        }
        composable("admin_verify_doc/{doctorId}") { backStackEntry ->
            if (currentUser?.role != "SUPER_ADMIN") {
                Text("Access denied.", modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center))
                return@composable
            }
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: return@composable
            AdminVerifyDoc(doctorId, viewModel, navController)
        }
        
        // Fallback for missing screens
        composable("placeholder") {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Screen under development")
            }
        }
    }
        }
    }
}

fun getHomeRoute(role: String?): String {
    return when(role) {
        "PATIENT" -> "patient_home"
        "DOCTOR" -> "doctor_home"
        "SUPER_ADMIN" -> "admin_home"
        else -> "login"
    }
}
