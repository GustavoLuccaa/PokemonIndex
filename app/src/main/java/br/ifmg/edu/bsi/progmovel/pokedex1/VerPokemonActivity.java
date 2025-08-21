package br.ifmg.edu.bsi.progmovel.pokedex1;

import static androidx.lifecycle.ViewModelProvider.Factory.from;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.squareup.picasso.Picasso;

// --- MODELOS USADOS NA CADEIA (ADD) ---
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.ChainLink;
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.EvolutionChain;
import br.ifmg.edu.bsi.progmovel.pokedex1.apimodel.PokemonSpecies;

// --- BINDING ---
import br.ifmg.edu.bsi.progmovel.pokedex1.databinding.ActivityVerPokemonBinding;

public class VerPokemonActivity extends AppCompatActivity {

    public static final String EXTRA_NOME_POKEMON =
            "br.ifmg.edu.bsi.progmovel.pokedex1.extra_nome_pokemon";

    private ActivityVerPokemonBinding binding;
    private VerPokemonViewModel vm;
    private PokedexApplication app; // (ADD) vamos inicializar no onCreate

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Primeiro, nós 'inflamos' os componentes de interface
        binding = ActivityVerPokemonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //Application para usar o repo
        app = (PokedexApplication) getApplication();

        // Daí, criamos (ou reaproveitamos, não sabemos) o nosso ViewModel
        vm = new ViewModelProvider(this, from(VerPokemonViewModel.initializer))
                .get(VerPokemonViewModel.class);

        // Agora, nós criamos vínculos entre os dados do viewModel
        // e os componentes de interface.
        // A lógica aqui é a seguinte:
        // uma vez que os dados do viewModel são modificados,
        // os observadores são acionados.
        // Aqui, meus observadores apenas atualizam os
        // componentes de interface com os dados novos.
        vm.getLoading().observe(this, (newV) -> binding.progressBar.setVisibility(newV));
        vm.getNome().observe(this, (newV) -> binding.textView.setText(newV));
        vm.getUrlImagem().observe(this, (newV) -> Picasso.get().load(newV).into(binding.imageView));
        vm.getHeight().observe(this, (altura) -> binding.tvAltura.setText("" + altura));
        vm.getWeight().observe(this, (peso) -> binding.tvPeso.setText("" + peso));

        // Aqui, eu recebo da activity anterior o nome do pokemon
        Intent intent = getIntent();
        String nomePokemon = "charmander";
        if (intent != null && intent.getStringExtra(EXTRA_NOME_POKEMON) != null) {
            nomePokemon = intent.getStringExtra(EXTRA_NOME_POKEMON);
        }

        // Bora carregar o monstro.
        vm.loadPokemon(nomePokemon);

        //Setando o botão com listener pra quando o user clicar mostrar a cadeia
        String finalNomePokemon = nomePokemon;
        binding.btnEvolucao.setOnClickListener(v -> {
            binding.tvCadeia.setText("Carregando cadeia evolutiva..."); //talvez eu retire isso, no começo gostei mas agr acho que pode ser desnecessário
            // executor da Application
            app.getExecutor().execute(() -> {
                try { // td em um try catch pra evitar erros grosseiros ou DUMPs
                    // evolution_chain.url
                    PokemonSpecies species = app.getPokemonRepo().buscarEspecie(finalNomePokemon.toLowerCase()); //isso já funciona, mas caso dê algum erro coloquei a mensagem bobinha (dá ponto extra fessor)
                    if (species == null || species.evolution_chain == null || species.evolution_chain.url == null) {
                        runOnUiThread(() -> binding.tvCadeia.setText("Não foi possível obter a cadeia."));
                        return;
                    }

                    // Pega o ID da URL
                    int idCadeia = parseIdFromUrl(species.evolution_chain.url);

                    // e aqui o evolution-chain/{id}
                    EvolutionChain chain = app.getPokemonRepo().buscarCadeia(idCadeia);
                    if (chain == null || chain.chain == null) {
                        runOnUiThread(() -> binding.tvCadeia.setText("Cadeia não encontrada.")); //isso já funciona, mas caso dê algum erro coloquei a mensagem bobinha (dá ponto extra fessor)
                        return;
                    }

                    // Mostra
                    String cadeiaTexto = buildChainText(chain.chain);

                    runOnUiThread(() -> binding.tvCadeia.setText(cadeiaTexto));

                } catch (Exception e) {
                    runOnUiThread(() -> binding.tvCadeia.setText("Erro: " + e.getMessage()));
                }
            });
        });
    }

    // funções que precisei usar pra fazer td funfar

    private int parseIdFromUrl(String url) { //usei pra extrair o ID que está no final da URL da cadeia, split simples
        String[] parts = url.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (!parts[i].isEmpty()) {
                return Integer.parseInt(parts[i]);
            }
        }
        throw new IllegalArgumentException("URL de cadeia inválida: " + url);
    }

    private String buildChainText(ChainLink node) { // essa é pra fazer a string de exibição da cadeia evolutiva.
        StringBuilder sb = new StringBuilder();
        ChainLink current = node;
        while (current != null && current.species != null) {
            if (sb.length() > 0) sb.append(" \u2192 "); // seta para direita
            sb.append(capitalize(current.species.name));
            if (current.evolves_to != null && !current.evolves_to.isEmpty()) {
                current = current.evolves_to.get(0); // só o primeiro ramo, simples
            } else {
                current = null;
            }
        }
        return sb.toString();
    }

    private String capitalize(String s) { //essa é besteirinha só pra deixar a primeira letra maiuscula, tipo  ''pichu'' vira Pichu
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
