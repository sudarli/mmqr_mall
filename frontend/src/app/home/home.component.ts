import { Component } from "@angular/core";

@Component({
	selector: "app-home",
	standalone: true,
	styles: [
		`
			.home-page {
				max-width: 500px;
				margin: 0 auto;
				padding: 16px 16px 64px;
				text-align: center;
				background: #f5f6fa;
				min-height: 100vh;
			}
			h1 {
				color: #1565c0;
				font-size: 24px;
				margin-bottom: 20px;
			}
			.panel {
				background: #fff;
				border: 1px solid #e0e0e0;
				border-radius: 12px;
				padding: 24px;
				box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
			}
			.muted {
				color: #757575;
				font-size: 14px;
			}
			.primary {
				display: inline-block;
				background: #1565c0;
				color: #fff;
				text-decoration: none;
				border-radius: 8px;
				padding: 12px 24px;
				font-size: 15px;
				font-weight: 600;
			}
			.primary:hover {
				background: #0d47a1;
			}
		`,
	],
	template: `
		<div class="home-page">
			<h1>MMQR Mall</h1>
			<div class="panel">
				<p class="muted">
					The mall and product pages. Open a draft order directly, e.g.
					<code>/orders/1/confirm</code>.
				</p>
			</div>
		</div>
	`,
})
export class HomeComponent {}
