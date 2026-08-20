package com.hendyapp.reactivesample

import android.os.Bundle
import android.widget.ToggleButton
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rxjava3.subscribeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role.Companion.Switch
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hendyapp.reactivesample.ui.theme.ReactiveSampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReactiveSampleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PlacePage(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun PlacePage(modifier: Modifier = Modifier, viewModel: MainViewModel = viewModel()) {
    val textFieldValue by viewModel.textFieldValue.subscribeAsState("")
    val searchResultValue by viewModel.searchResultValue.subscribeAsState("")
    val searchResultShown by viewModel.searchResultShown.subscribeAsState(false)
    val placeList by viewModel.placeList.subscribeAsState(null)
    val isMinimum3WordFilter by viewModel.isMinimum3WordFilter.subscribeAsState(false)

    val activity = LocalActivity.current

    LaunchedEffect(placeList) {
        placeList?.let { placeListNonNullable ->
            viewModel.updateSearchResultValue(
                textNotFound = activity?.getString(R.string.result_not_found).orEmpty(),
                textFound = activity?.getString(R.string.result_with_count, placeListNonNullable.size).orEmpty(),
                isResultsEmpty = placeListNonNullable.isEmpty()
            )
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = modifier
        ) {
            TextField(
                value = textFieldValue,
                onValueChange = { text ->
                    viewModel.updateTextFieldValue(text)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Minimum 3 word")
                Switch(
                    modifier = Modifier.weight(1F),
                    checked = isMinimum3WordFilter,
                    onCheckedChange = { checked -> viewModel.updateMinimum3WordFilter(checked) }
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1F)
                    .fillMaxWidth(),
            ) {
                items(placeList.orEmpty()) { place ->
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = place
                    )
                }
            }
        }
        if(searchResultShown)
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                shape = RoundedCornerShape(4.dp)
            ) {
                Row(modifier = Modifier.padding(8.dp)) {
                    Text(
                        modifier = Modifier,
                        textAlign = TextAlign.Center,
                        text = searchResultValue
                    )
                }
            }
    }
}

@Preview(showBackground = true)
@Composable
fun PlacePagePreview() {
    ReactiveSampleTheme {
        PlacePage()
    }
}