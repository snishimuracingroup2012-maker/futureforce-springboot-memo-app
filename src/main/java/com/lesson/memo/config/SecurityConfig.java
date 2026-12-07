package com.lesson.memo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.lesson.memo.security.AdminDetailService;

@Configuration// 設定クラスであることを示す
@EnableWebSecurity//Spring SecurityのWebセキュリティ機能を有効化
public class SecurityConfig {
	
	@Autowired
	private AdminDetailService adminDetailService;
	
	
	@Bean//パスワードハッシュ化方式の設定
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean//セキュリティ設定を行い、生成したフィルターチェーンをBeanとして登録する
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		//アクセス権限の設定
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/admin/signup", "/admin/create", "/admin/signin").permitAll()
				.requestMatchers("/css/**","/js/**").permitAll()
				.anyRequest().authenticated());
		
		//ログインの設定
		http.formLogin(login -> login
				.loginPage("/admin/signin")//ログイン画面の指定
				.loginProcessingUrl("/admin/signin")//ログイン処理を受け付けるURLを指定
				.usernameParameter("email")//ユーザー名の代わりにメールアドレスを使用する
				.defaultSuccessUrl("/memos", true)//ログイン成功後は必ずメモ一覧画面に遷移する
				.permitAll());//ログイン関連のURLへのアクセスを許可する
		
		//ログアウトの設定
		http.logout(logout -> logout
				.logoutUrl("/logout")//ログアウト処理を受けるURLを指定する
				.logoutSuccessUrl("/admin/signin")//ログアウト成功後の遷移先を指定する
				.permitAll());//ログアウト関連のURLへのアクセスを許可する
		
		//認証に使用するUserDetailsServiceの設定
		http.userDetailsService(adminDetailService);
		
		return http.build();
	}
	
	
	

}
