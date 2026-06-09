package com.paandaaa.luma.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.paandaaa.luma.R
import com.paandaaa.luma.ui.navigation.Screens


@Composable
fun SkinAnalyserCard(
    onTryNowClick: () -> Unit // Add this parameter
) {

    Box(
        modifier = Modifier
            .clipToBounds()
            .fillMaxWidth()
            .height(196.dp)
            .clip(
                shape = RoundedCornerShape(16.dp)
            )
            .background(
                color = Color(0xFFFFD9E4),
                shape = RoundedCornerShape(size = 16.dp)
            )
    ){
        Row {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(220.dp)
                    .padding(horizontal = 32.dp)
                    .absolutePadding(top = 36.dp)
            ) {
                Text(
                    text = "Skin Analyze",
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "find out what your skin says about you!",
                    style = TextStyle(
                        color = Color.Gray,
                        fontSize = 14.sp,
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onTryNowClick,
                    colors = ButtonColors(
                        containerColor = Color(0xFFE91E8C),
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.Black
                    ),
                    modifier = Modifier.width(112.dp)
                ) {
                    Text(
                        text = "Try Now"
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Image(
                contentScale = ContentScale.None,
                contentDescription = "Analyzer Avatar",
                painter = painterResource(
                    id = R.drawable.analyzer_avatar,
                ),
            )
        }
    }
}