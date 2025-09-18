package com.example.ai01.service;

import com.example.ai01.record.ActorsFilms;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {
    // ChatClient <-- OpenAiChatModel, OllamaChatModel

    //private final OpenAiChatModel openAiChatModel;
    private final OllamaChatModel ollamaChatModel;
   // private final ChatClient openAi;
    private final ChatClient ollama;
    // DI
    public ChatService(OllamaChatModel ollamaChatModel1, OllamaChatModel ollamaChatModel) {
        this.ollamaChatModel = ollamaChatModel1;
       // this.openAi = ChatClient.builder(openAiChatModel).build();
        this.ollama = ChatClient.builder(ollamaChatModel).build();
    }
    // 5명의 학생정보(text, file_excel, db)를 LLM에 넣어주기
    // 호텔고객대응메뉴얼(text, excel, pdf)->(사람, LLM)
    // RAG(임베딩-vector -> DB(vector database:PostgreSQL+PGVector)) : 전처리
    private static final String students= """
            이름 : 나길동 | 학교 : 광주서석고 | 전화 : 000-1111-1111
            이름 : 조길동 | 학교 : 광주광덕고 | 전화 : 000-1112-1111 
            이름 : 김길동 | 학교 : 광주인성고 | 전화 : 000-1113-1111
            이름 : 이길동 | 학교 : 광주대동고 | 전화 : 000-1114-1111
            이름 : 박길동 | 학교 : 광주석산고 | 전화 : 000-1115-1111
            """;
    // 역할, 규칙 적용
    public static final String systemRule= """
            당신은 HR 도우미 입니다.
            아래 학생 목록(5명) 정보만 근거로 JSON 형식으로 답하세요.
            목록에 없는 이름이나 정보는 "목록에 없습니다."라고 답하세요.
            응답은 한국어로 하세요.
            요청이 특정 필드(학교/전화)라면 그 필드만 간결하게 답하세요.
            JSON 예시:
            {
              "name" : "홍길동",
              "school" : "전남고",
              "phone" : "000-0000-0000"
            }
            목록에 없는 경우 JSON 예시:
            {
              "content":"목록에 없습니다."
            }
                        
            """;

    public String ollama(String question){
        //ChatClient client=ChatClient.builder(ollamaChatModel).build();
        // 사용자 메세지 만들기 + 정보추가 -> 프롬프트 스터핑
/*        String userMsg= """
                [학생목록시작]
                %s
                [학생목록끝]
                
                질문: %s
                """.formatted(students, question);*/
        String template= """
                [학생목록시작]
                 {students}
                [학생목록끝]
                
                질문 : {question}
                """;
        PromptTemplate pt=new PromptTemplate(template);
        Map<String, Object> placeHolder= Map.of("students",students, "question",question);
        Prompt prompt=pt.create(placeHolder);

        String res=ollama.prompt(prompt)
                .system(systemRule)
                // 파라메터를 이용한 프롬프팅
/*                .user(u->u.text("[학생목록시작] {students} [학생목록끝] 질문: {question}")
                        .param("students", students)
                        .param("question", question)
                )*/
                .call()
                .content();

        return res;
    }
    // String -> Conntroller(BeanOutputConverter) --> 응답
    public ActorsFilms actorsFilms(String actor){
      return ollama.prompt()
              .user(u -> u.text("Generate the filmography of 5 movies for {actor}.")
                      .param("actor", actor))
              .call()
              .entity(ActorsFilms.class); // BeanOutputConverter
    }

    public ActorsFilms actorsFilms1(String actor){
        BeanOutputConverter<ActorsFilms> beanOutputConverter =
                new BeanOutputConverter<>(ActorsFilms.class); // JSON

        String format = beanOutputConverter.getFormat();
        System.out.println(format);
        //String name = "Tom Hanks";

        String template = """
        반드시 아래 JSON 스키마를 따르세요.
        설명/코드블럭/추가 텍스트는 사용 금지합니다.
        actor 국가의 언어로 답해주세요.
        
        Generate the filmography of 5 movies for {actor}.
        {format}
        """;

        PromptTemplate pt=new PromptTemplate(template);
        Map<String, Object> vars=Map.of("format", format, "actor", actor);
        Prompt prompt=pt.create(vars);

        Generation generation=ollamaChatModel.call(prompt).getResult();
        ActorsFilms actorsFilms = beanOutputConverter.convert(generation.getOutput().getText());
        return  actorsFilms;
    }
    // ParameterizedTypeReference
    public List<ActorsFilms> actorsFilms2(String actor){
        return ollama.prompt()
                .user("Generate the filmography of 5 movies for Tom Hanks and Bill Murray.")
                .call()
                .entity(new ParameterizedTypeReference<List<ActorsFilms>>() {}); // BeanOutputConverter
    }
    // MapOutputConverter
    public Map<String,Object> maps(){
        Map<String, Object> result = ollama.prompt()
                .user(u -> u.text("Provide me a List of {subject}")
                        .param("subject", "an array of numbers from 1 to 9 under they key name 'numbers'"))
                .call()
                .entity(new ParameterizedTypeReference<Map<String, Object>>() {});

        return result;
    }
}
