package com.example.myapplication.ui.filmes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.Filmes
import com.example.myapplication.data.repository.FilmesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FilmesUiState(
    val listaDeFilmes: List<Filmes> = emptyList(),
    val nome: String = "",
    val descricao: String = "",
    val filmeEmEdicao: Filmes? = null
){
    val textoBotao: String
        get() = if(filmeEmEdicao == null) "Add" else "Atualizar"
}

class FilmesViewModel(private val repository: FilmesRepository): ViewModel(){

    private val _uiState = MutableStateFlow(FilmesUiState())
    val uiState: StateFlow<FilmesUiState> = _uiState.asStateFlow()

    init{

    }

    fun onNomeChange(novoNome: String){
        _uiState.update { it.copy(nome = novoNome) }
    }

    fun onDescricaoChange(novaDescricao:String){
        _uiState.update { it.copy(descricao = novaDescricao) }
    }

    fun onEditar(filme: Filmes) {
        _uiState.update {
            it.copy(
                nome = filme.nome,
                filmeEmEdicao = filme,
                descricao = filme.desc
            )
        }
    }

    fun onDeletar(filme: Filmes) {
        viewModelScope.launch {
            repository.deletarFilme(filme)
        }
    }

    fun onSalvar(){

        val state = _uiState.value

        if (state.nome.isBlank() || state.descricao.isBlank()) return;

        val filmeParaSalvar = state.filmeEmEdicao?.copy(
            nome = state.nome,
            desc = state.descricao
        ) ?: Filmes(
            nome = state.nome,
            desc = state.descricao
        )

        viewModelScope.launch {
            if (state.filmeEmEdicao == null){
                // val filmeParaSalvar = Filmes(nome = state.nome, desc = state.descricao)
                repository.inserirFilme(filmeParaSalvar)
            }else{
                // val filmeParaSalvar = state.filmeEmEdicao.copy(nome = state.nome, desc = state.descricao)
                repository.atualizarFilme(filmeParaSalvar)
            }
        }

        limparCampos()
    }

    private fun limparCampos(){
        _uiState.update {
            it.copy(
                nome = "",
                descricao = "",
                filmeEmEdicao = null
            )
        }
    }

}
