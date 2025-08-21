package br.ifmg.edu.bsi.progmovel.pokedex1.dados;

import java.io.IOException;

import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.EvolutionChain;
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.Pokeapi;
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.Pokemon;
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.PokemonSpecies;

public class PokemonRepo {
    private Pokeapi api;

    public PokemonRepo(Pokeapi api) {
        this.api = api;
    }

    public Pokemon buscar(String nome) throws IOException {
        return api.fetch(nome).execute().body();
    }

    public PokemonSpecies buscarEspecie(String nome) throws IOException {
        return api.fetchSpecies(nome).execute().body();
    }

    public EvolutionChain buscarCadeia(int idCadeia) throws IOException {
        return api.fetchEvolutionChain(idCadeia).execute().body();
    }
}

