package ru.axas.heronic.screens.idea.edit.content

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import ru.axas.heronic.screens.idea.edit.NewIdeaScreenState
import ru.axas.heronic.screens.idea.edit.NewIdeaViewModel

@Composable
fun NewIdeaDetailsScreen(
    viewModel: NewIdeaViewModel,
    viewState: NewIdeaScreenState,
    makeMessage: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {

    BackHandler(onBack = onBackClick)


}