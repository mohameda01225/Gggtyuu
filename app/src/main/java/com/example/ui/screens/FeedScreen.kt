package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FeedFilter
import com.example.data.FeedPostEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.SonaAvatar
import com.example.ui.components.VipOrFounderBadge
import com.example.ui.theme.PkRed

@Composable
fun FeedScreen(
    filter: FeedFilter,
    posts: List<FeedPostEntity>,
    onFilterChange: (FeedFilter) -> Unit,
    onPublish: (String, String?) -> Unit,
    onLike: (FeedPostEntity) -> Unit,
    onComment: (FeedPostEntity) -> Unit,
    onInspectAuthor: (FeedPostEntity) -> Unit,
) {
    var showComposer by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text("الحائط (Moments)", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeedFilter.entries.forEach { f ->
                            FilterChip(
                                selected = filter == f,
                                onClick = { onFilterChange(f) },
                                label = { Text(f.labelAr) },
                                leadingIcon = if (filter == f) {
                                    { Icon(if (f == FeedFilter.TOP) Icons.Rounded.Whatshot else Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                            )
                        }
                    }
                }
            }

            items(posts, key = { it.id }) { post ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onInspectAuthor(post) },
                        ) {
                            SonaAvatar(
                                avatarRes = post.authorAvatarRes,
                                contentDescription = post.authorName,
                                size = 44.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                                    Spacer(Modifier.width(6.dp))
                                    VipOrFounderBadge(post.authorBadge, isFounder = post.authorBadge.contains("مؤسس"))
                                }
                                Text(
                                    "ID: ${post.authorId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (post.content.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(post.content, style = MaterialTheme.typography.bodyLarge)
                        }
                        if (!post.imageUri.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            AsyncImage(
                                model = post.imageUri,
                                contentDescription = "صورة المنشور",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                        ) {
                            TextButton(onClick = { onLike(post) }) {
                                Icon(
                                    if (post.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "إعجاب",
                                    tint = if (post.isLiked) PkRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("${post.likesCount}")
                            }
                            TextButton(onClick = { onComment(post) }) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "تعليق")
                                Spacer(Modifier.width(6.dp))
                                Text("${post.commentsCount}")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("new_post_fab"),
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = "نشر على الحائط")
        }
    }

    if (showComposer) {
        var text by remember { mutableStateOf("") }
        var pickedUri by remember { mutableStateOf<Uri?>(null) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) pickedUri = uri
        }
        AlertDialog(
            onDismissRequest = { showComposer = false },
            title = { Text("منشور جديد على الحائط") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("شارك لحظتك مع أصدقاء سوناماتش...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (pickedUri != null) {
                        AsyncImage(
                            model = pickedUri,
                            contentDescription = "معاينة الصورة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
                        )
                    }
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedUri == null) "إضافة صورة" else "تغيير الصورة")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPublish(text, pickedUri?.toString())
                        showComposer = false
                    },
                    enabled = text.isNotBlank() || pickedUri != null,
                ) { Text("نشر الآن") }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) { Text("إلغاء") }
            },
        )
    }
}
