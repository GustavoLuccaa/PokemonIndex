package br.ifmg.edu.bsi.progmovel.pokedex1.apimodel;

public class PokemonSpecies {
    public int id;
    public APIResource evolution_chain;

    public static class APIResource {
        public String url;
    }
}
