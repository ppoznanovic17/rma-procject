package rs.edu.raf.rma.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rs.edu.raf.rma.presentation.common.ShowtimeAccentRed
import rs.edu.raf.rma.presentation.common.ShowtimeBackground
import rs.edu.raf.rma.presentation.common.ShowtimeColorScheme

@Composable
fun AuthLandingScreen(
    onLoginClick: () -> Unit,
    onSignupClick: () -> Unit,
) {
    MaterialTheme(colorScheme = ShowtimeColorScheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ShowtimeBackground)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎬", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Showtime",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = "Your movies. Your lists. Your profile.",
                color = Color(0xFF8B95A5),
                modifier = Modifier.padding(top = 8.dp, bottom = 40.dp),
            )
            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ShowtimeAccentRed),
            ) {
                Text("Log in")
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onSignupClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Create account", color = Color.White)
            }
        }
    }
}
