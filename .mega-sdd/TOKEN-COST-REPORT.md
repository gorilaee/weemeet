# Token cost report (cost-weighted)

- **Raw tokens:** 11.4M (11,413,510)
- **Cost-weighted:** 1.7M (1,666,338) cost-equivalent input tokens
- **Overstatement:** raw is **6.85x** the real cost (cache_read bills 0.1x; output 5x). Judge spend by the cost-weighted number.

| Token type | weight | raw | cost-weighted |
|---|---:|---:|---:|
| input_tokens | x1.00 | 428,936 | 428,936 |
| cache_creation_input_tokens | x1.25 | 0 | 0 |
| cache_read_input_tokens | x0.10 | 10,956,218 | 1,095,622 |
| output_tokens | x5.00 | 28,356 | 141,780 |

## By skill (cost-weighted, descending)

| Skill | turns | raw | cost-weighted | % of cost |
|---|---:|---:|---:|---:|
| mega-sdd:mega-sdd | 119 | 11,413,510 | 1,666,338 | 100.0% |

> Cost weights are Opus price ratios relative to 1 uncached input token (input x1, cache_creation x1.25, cache_read x0.1, output x5). The cost-weighted total is a price-faithful unit, not a raw count.
