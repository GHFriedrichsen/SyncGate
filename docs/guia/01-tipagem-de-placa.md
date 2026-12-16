# Exercício 1: tipagem de placa

**Requisitos:** RN04, RF11 e a seção 5.1 dos requisitos.
**Quem codifica:** você. **Revisão:** Claude.
**Precisa de banco ou Docker?** Não. É Java puro, com teste de unidade.

## Por que começar por aqui

- É uma regra **crítica** e precisa de teste automático (RNF63).
- Não depende de Spring, banco ou login. Você aprende Java (record, String, regex, List, stream, Optional) sem dez coisas novas ao mesmo tempo.
- No exercício 2, as regras vêm da tabela `formato_placa` no banco (RNF60). Esse código continua igual: só muda quem entrega a lista de formatos.

## O que construir

Pasta: `api/src/main/java/com/syncgate/api/placa/`

| Arquivo | O que é |
|---|---|
| `FormatoPlaca.java` | Um **record** com `padrao` (ex.: `"LLLNLNN"`), `pais` (ex.: `"Brasil Mercosul"`) e `veiculo` (ex.: `"carro e moto"`) |
| `ResultadoTipagem.java` | Um **record** com `placaNormalizada` e `candidatos` (`List<FormatoPlaca>`). Métodos: `identificada()` e `principal()` |
| `TipagemPlaca.java` | A classe que faz o trabalho: recebe a lista de formatos no construtor e tem o método `tipar(String)` |

### Regras (seção 5.1)

1. **Normalizar:** maiúsculas, sem espaço, hífen ou ponto. `" abc-1d23 "` vira `"ABC1D23"`.
2. **Comparar** com cada formato. No padrão, `L` é uma letra de A a Z e `N` é um dígito de 0 a 9.
3. **Nenhum formato bate:** devolve o resultado com a lista de candidatos **vazia**. A placa **não** é recusada.
4. **Um ou mais batem:** devolve **todos** os que batem, **na mesma ordem da lista recebida**. A ordem é a prioridade do local (Brasil primeiro). `principal()` é o primeiro da lista.
5. Placa `null` ou só com espaços lança `IllegalArgumentException`. É erro de programação, não do porteiro.

### Assinaturas esperadas

O teste abaixo usa estas assinaturas. O corpo dos métodos é com você.

```java
public record FormatoPlaca(String padrao, String pais, String veiculo) { }

public record ResultadoTipagem(String placaNormalizada, List<FormatoPlaca> candidatos) {
    public boolean identificada() { /* você */ }
    public Optional<FormatoPlaca> principal() { /* você */ }
}

public class TipagemPlaca {
    public TipagemPlaca(List<FormatoPlaca> formatos) { /* você */ }
    public static String normalizar(String placa) { /* você */ }
    public ResultadoTipagem tipar(String placa) { /* você */ }
}
```

## Conceitos de Java que você vai usar

Os exemplos usam **outro assunto** de propósito, para não entregar a resposta.

**record:** classe só de dados, imutável. O Java gera construtor, getters, `equals`, `hashCode` e `toString`.

```java
public record Produto(String nome, int preco) {
    public boolean caro() {
        return preco > 100;
    }
}

var p = new Produto("Cadeira", 150);
p.nome();   // "Cadeira"  (o getter não tem "get" na frente)
p.caro();   // true
```

**String e regex:**

```java
"Olá Mundo".toUpperCase();          // "OLÁ MUNDO"
"a-b c.d".replaceAll("[-. ]", "");  // "abcd"  ([...] = qualquer um desses caracteres)
"2026".matches("[0-9]{4}");         // true    ({4} = exatamente 4 vezes)
"AB12".matches("[A-Z][A-Z][0-9][0-9]"); // true
```

Dica: `String` tem `.chars()` e também dá para percorrer letra a letra com `for (char c : texto.toCharArray())`. Um `StringBuilder` monta uma String aos pedaços.

**List e stream** (filtrar uma lista mantendo a ordem):

```java
List<Produto> produtos = List.of(
        new Produto("Cadeira", 150),
        new Produto("Copo", 10),
        new Produto("Mesa", 400));

List<Produto> caros = produtos.stream()
        .filter(p -> p.preco() > 100)   // fica só quem passa no teste
        .toList();                      // [Cadeira, Mesa], na ordem original
```

**Optional:** "pode ter um valor ou não", em vez de devolver `null`.

```java
Optional<Produto> primeiro = caros.isEmpty()
        ? Optional.empty()
        : Optional.of(caros.getFirst());

primeiro.map(Produto::nome).orElse("nenhum");   // "Cadeira"
```

**Exceção:**

```java
if (nome == null || nome.isBlank()) {
    throw new IllegalArgumentException("nome é obrigatório");
}
```

**Pergunta para pensar:** se o `tipar` for chamado mil vezes, vale a pena converter `"LLLNLNN"` em regex a cada chamada? Onde dá para fazer isso **uma vez só**?

## O teste (o enunciado)

Crie `api/src/test/java/com/syncgate/api/placa/TipagemPlacaTest.java` com o conteúdo abaixo. Ele não compila até você criar as três classes. É normal: o objetivo é deixar tudo verde.

```java
package com.syncgate.api.placa;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TipagemPlacaTest {

    // Ordem = prioridade do local (Brasil primeiro).
    static final FormatoPlaca BR_MERCOSUL = new FormatoPlaca("LLLNLNN", "Brasil Mercosul", "carro e moto");
    static final FormatoPlaca BR_ANTIGA   = new FormatoPlaca("LLLNNNN", "Brasil antigo", "carro e moto");
    static final FormatoPlaca URUGUAI     = new FormatoPlaca("LLLNNNN", "Uruguai Mercosul", "carro e moto");
    static final FormatoPlaca ARG_CARRO   = new FormatoPlaca("LLNNNLL", "Argentina Mercosul", "carro");
    static final FormatoPlaca PARAGUAI_MOTO = new FormatoPlaca("NNNLLLL", "Paraguai Mercosul", "moto");

    final TipagemPlaca tipagem = new TipagemPlaca(
            List.of(BR_MERCOSUL, BR_ANTIGA, URUGUAI, ARG_CARRO, PARAGUAI_MOTO));

    @Test
    void normalizaMaiusculasEspacosHifenEPonto() {
        assertThat(TipagemPlaca.normalizar(" abc-1d23 ")).isEqualTo("ABC1D23");
        assertThat(TipagemPlaca.normalizar("abc.1234")).isEqualTo("ABC1234");
        assertThat(TipagemPlaca.normalizar("ab 123 cd")).isEqualTo("AB123CD");
    }

    @Test
    void placaMercosulBrasileira() {
        var r = tipagem.tipar("abc-1d23");

        assertThat(r.placaNormalizada()).isEqualTo("ABC1D23");
        assertThat(r.identificada()).isTrue();
        assertThat(r.candidatos()).containsExactly(BR_MERCOSUL);
        assertThat(r.principal()).contains(BR_MERCOSUL);
    }

    @Test
    void colisaoBrasilAntigoEUruguaiRespeitaAPrioridade() {
        var r = tipagem.tipar("SBA1234");

        assertThat(r.candidatos()).containsExactly(BR_ANTIGA, URUGUAI);
        assertThat(r.principal()).contains(BR_ANTIGA);
    }

    @Test
    void argentinaEParaguai() {
        assertThat(tipagem.tipar("AB123CD").principal()).contains(ARG_CARRO);
        assertThat(tipagem.tipar("123ABCD").principal()).contains(PARAGUAI_MOTO);
    }

    @Test
    void placaDesconhecidaNaoEhRecusada() {
        var r = tipagem.tipar("12-ab");

        assertThat(r.placaNormalizada()).isEqualTo("12AB");
        assertThat(r.identificada()).isFalse();
        assertThat(r.candidatos()).isEmpty();
        assertThat(r.principal()).isEmpty();
    }

    @Test
    void letraNoLugarDeNumeroNaoBate() {
        // "ABCD234": 4 letras, não bate com LLLNNNN
        assertThat(tipagem.tipar("ABCD234").identificada()).isFalse();
    }

    @Test
    void placaVaziaEhErroDeProgramacao() {
        assertThatThrownBy(() -> tipagem.tipar(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tipagem.tipar("   ")).isInstanceOf(IllegalArgumentException.class);
    }

}
```

## Como rodar só este teste

No IntelliJ: seta verde ao lado de `class TipagemPlacaTest`. No terminal, dentro de `api/`:

```powershell
.\mvnw.cmd test -Dtest=TipagemPlacaTest
```

Esse teste não sobe Spring nem Docker, então roda em segundos.

## Quando terminar

Com tudo verde, peça a revisão. Vou olhar:

- se o código está legível (nomes, tamanho dos métodos);
- a pergunta da regex compilada uma vez só;
- casos que o teste não cobre.

## Próximos exercícios (prévia)

2. **Tabela `formato_placa`:** primeira migration do Flyway, primeira `@Entity` e primeiro `Repository`. A `TipagemPlaca` passa a receber os formatos do banco.
3. **Empresa de portaria, local e posto:** primeiro CRUD completo (controller, DTO, validação, service, erros 400 e 404).
4. **Login:** usuário, senha com hash, JWT e refresh token (RF01, RF07, RNF36).
