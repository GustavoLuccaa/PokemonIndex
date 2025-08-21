package br.ifmg.edu.bsi.progmovel.pokedex1.apimodel;

import java.util.List;

public class ChainLink {
    public NamedAPIResource species;
    public List<ChainLink> evolves_to;
}
