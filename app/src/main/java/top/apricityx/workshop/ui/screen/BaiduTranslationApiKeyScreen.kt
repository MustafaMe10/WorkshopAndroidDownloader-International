package top.apricityx.workshop.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.apricityx.workshop.BaiduTranslationApiKeyUiState
import top.apricityx.workshop.R
import top.apricityx.workshop.ui.component.MessageTone
import top.apricityx.workshop.ui.component.WorkshopMessageBanner
import top.apricityx.workshop.ui.component.WorkshopPanelCard
import top.apricityx.workshop.ui.component.WorkshopButton
import top.apricityx.workshop.ui.component.WorkshopOutlinedButton
import top.apricityx.workshop.ui.component.WorkshopOutlinedTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import top.apricityx.workshop.ui.theme.workshopChromePadding
import top.apricityx.workshop.ui.i18n.appText

@Composable
fun BaiduTranslationApiKeyScreen(
    state: BaiduTranslationApiKeyUiState,
    onAppIdChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onSave: () -> Unit,
    onTestTranslation: () -> Unit,
    onOpenApiKeyGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .workshopChromePadding(topExtra = 16.dp, bottomExtra = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WorkshopPanelCard {
            Text(appText("Baidu AI text translation credentials", "百度大模型文本翻译凭据", "بيانات اعتماد ترجمة النصوص بالذكاء الاصطناعي من Baidu"), style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (state.hasSavedCredentials) {
                    appText("Complete credentials are already saved. Saving changes will overwrite them; clearing the fields and saving removes the local configuration.", "当前已经保存过完整凭据。修改后点保存会覆盖原值；清空后保存可移除本地配置。", "تم حفظ بيانات اعتماد كاملة بالفعل. سيؤدي حفظ التعديلات إلى استبدالها؛ ومسح الحقول ثم الحفظ يزيل الإعدادات المحلية.")
                } else {
                    appText("Enter both the AppID and API Key for Baidu AI text translation. Saving empty fields clears the corresponding local settings.", "需要同时填写百度大模型文本翻译的 AppID 和 API Key。留空后保存会清除对应本地配置。", "أدخل كلاً من AppID وAPI Key لترجمة النصوص بالذكاء الاصطناعي من Baidu. حفظ الحقول فارغة يمسح الإعدادات المحلية المقابلة.")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            WorkshopOutlinedTextField(
                value = state.appIdInput,
                onValueChange = onAppIdChange,
                label = { Text("AppID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            WorkshopOutlinedTextField(
                value = state.apiKeyInput,
                onValueChange = onApiKeyChange,
                label = { Text("API Key") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            WorkshopButton(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(appText("Save", "保存", "حفظ"))
            }

            WorkshopOutlinedButton(
                onClick = onTestTranslation,
                enabled = !state.isTesting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 8.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(appText("Testing translation…", "正在测试翻译…", "جارٍ اختبار الترجمة…"))
                } else {
                    Text(appText("Test translation", "测试翻译", "اختبار الترجمة"))
                }
            }
        }

        WorkshopPanelCard {
            Text(appText("Sample text", "示例文本", "نص تجريبي"), style = MaterialTheme.typography.titleMedium)
            Text(
                text = state.sampleSourceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            state.testResultText?.let { testResultText ->
                Text(appText("Test result", "测试结果", "نتيجة الاختبار"), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = testResultText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            state.testFailureReason?.let { testFailureReason ->
                Text(
                    text = appText("Failure reason", "失败原因", "سبب الفشل"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = testFailureReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        state.message?.let { message ->
            WorkshopMessageBanner(
                message = message,
                tone = MessageTone.Success,
            )
        }

        BaiduTranslationTutorialCard(
            onOpenApiKeyGuide = onOpenApiKeyGuide,
        )
    }
}

@Composable
private fun BaiduTranslationTutorialCard(
    onOpenApiKeyGuide: () -> Unit,
) {
    WorkshopPanelCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(appText("Tutorial", "教程", "شرح"), style = MaterialTheme.typography.titleLarge)
            WorkshopOutlinedButton(
                onClick = onOpenApiKeyGuide,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(appText("Open Baidu Translation Open Platform", "打开百度翻译开放平台", "فتح منصة Baidu للترجمة"))
            }

            baiduTutorialSteps().forEachIndexed { index, step ->
                BaiduTranslationTutorialStep(
                    stepNumber = index + 1,
                    step = step,
                    topPadding = if (index == 0) 0.dp else 4.dp,
                )
            }
        }
    }
}

@Composable
private fun BaiduTranslationTutorialStep(
    stepNumber: Int,
    step: BaiduTutorialStep,
    topPadding: Dp,
) {
    Column(
        modifier = Modifier.padding(top = topPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "$stepNumber. ${step.text}",
            style = MaterialTheme.typography.titleMedium,
        )

        step.note?.let { note ->
            Text(
                text = note,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        step.imageResId?.let { imageResId ->
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = step.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.FillWidth,
            )
        }
    }
}

private data class BaiduTutorialStep(
    val text: String,
    val imageResId: Int? = null,
    val note: String? = null,
)

@Composable
private fun baiduTutorialSteps(): List<BaiduTutorialStep> = listOf(
    BaiduTutorialStep(
        text = appText("Open the Baidu Translation Open Platform.", "进入百度翻译开放平台。", "ادخل إلى منصة Baidu للترجمة."),
        note = appText("Entry point: `https://fanyi-api.baidu.com/product/13`", "入口地址：`https://fanyi-api.baidu.com/product/13`", "رابط الدخول: `https://fanyi-api.baidu.com/product/13`"),
    ),
    BaiduTutorialStep(
        text = appText("Tap “Use now”.", "点击“立即使用”。", "اضغط على «استخدم الآن»."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_02,
    ),
    BaiduTutorialStep(
        text = appText("Enter your personal information as prompted.", "根据提示填写个人信息。", "أدخل معلوماتك الشخصية حسب التعليمات."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_03,
    ),
    BaiduTutorialStep(
        text = appText("Complete identity verification.", "完成实名认证。", "أكمل التحقق من الهوية."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_04,
    ),
    BaiduTutorialStep(
        text = appText("After verification, return to the console and tap “Activate now”.", "认证完成后回到控制台，点击“立即开通”。", "بعد التحقق، ارجع إلى لوحة التحكم واضغط على «التفعيل الآن»."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_05,
    ),
    BaiduTutorialStep(
        text = appText("Select “AI text translation”.", "选择“大模型文本翻译”。", "اختر «ترجمة النصوص بالذكاء الاصطناعي»."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_06,
    ),
    BaiduTutorialStep(
        text = appText("Enter some test information and submit the application.", "随便填一点测试内容后提交申请。", "أدخل بعض بيانات الاختبار ثم أرسل الطلب."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_07,
    ),
    BaiduTutorialStep(
        text = appText("Return to the main page and tap “Developer information”.", "回到主界面，点击“开发者信息”。", "ارجع إلى الصفحة الرئيسية واضغط على «معلومات المطوّر»."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_08,
    ),
    BaiduTutorialStep(
        text = appText("Make a note of the AppID.", "把 AppID 记下来。", "احتفظ بمعرّف AppID."),
    ),
    BaiduTutorialStep(
        text = appText("Open “API Key management” and create a new API Key. You can choose any name.", "进入“API Key 管理”，创建一个新的 API Key，名称可以随便填。", "افتح «إدارة API Key» وأنشئ مفتاحاً جديداً. يمكنك اختيار أي اسم."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_10,
    ),
    BaiduTutorialStep(
        text = appText("Make a note of the new API Key as well.", "把新建出来的 API Key 也记下来。", "احتفظ أيضاً بمفتاح API Key الجديد."),
        imageResId = R.drawable.baidu_ai_text_tutorial_step_10_result,
    ),
    BaiduTutorialStep(
        text = appText("Return to the app, enter the AppID and API Key in the settings above, then save.", "回到 App，把 AppID 和 API Key 填进上面的配置区后保存即可使用。", "ارجع إلى التطبيق، وأدخل AppID وAPI Key في الإعدادات أعلاه، ثم احفظ."),
    ),
)
