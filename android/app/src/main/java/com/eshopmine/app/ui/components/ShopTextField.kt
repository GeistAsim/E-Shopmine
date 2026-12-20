package com.eshopmine.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eshopmine.app.ui.theme.ShopColors
import com.eshopmine.app.ui.theme.ShopFonts
import com.eshopmine.app.ui.theme.ShopRadii
import com.eshopmine.app.ui.theme.ShopTextStyles

@Composable
fun ShopLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    textStyle: TextStyle = ShopTextStyles.Input,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val isError = !errorMessage.isNullOrBlank()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            color = ShopColors.TextPrimary,
            fontFamily = ShopFonts.Sans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            isError = isError,
            textStyle = textStyle,
            placeholder = {
                Text(
                    text = placeholder,
                    color = ShopColors.TextSecondary,
                    fontFamily = ShopFonts.Sans,
                    fontSize = 14.sp,
                )
            },
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(ShopRadii.Control),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isError) ShopColors.DangerBgSubtle else ShopColors.InputBg,
                unfocusedContainerColor = if (isError) ShopColors.DangerBgSubtle else ShopColors.InputBg,
                disabledContainerColor = ShopColors.Muted,
                errorContainerColor = ShopColors.DangerBgSubtle,
                focusedBorderColor = ShopColors.InputBorderFocus,
                unfocusedBorderColor = ShopColors.InputBorderSubtle,
                disabledBorderColor = ShopColors.GlassBorder,
                errorBorderColor = ShopColors.DangerLight,
                focusedTextColor = textStyle.color,
                unfocusedTextColor = textStyle.color,
                disabledTextColor = ShopColors.TextSecondary,
                cursorColor = ShopColors.Accent,
            ),
        )

        if (isError) {
            Text(
                text = errorMessage!!,
                color = ShopColors.Danger,
                fontFamily = ShopFonts.Sans,
                fontSize = 12.sp,
            )
        }
    }
}
